package br.gov.rs.canoas.bettercanoas.domain.pontocoleta;

import br.gov.rs.canoas.bettercanoas.domain.bairro.Bairro;
import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroRepository;
import br.gov.rs.canoas.bettercanoas.domain.bairro.SlugUtils;
import br.gov.rs.canoas.bettercanoas.domain.material.Material;
import br.gov.rs.canoas.bettercanoas.domain.material.MaterialRepository;
import br.gov.rs.canoas.bettercanoas.domain.shared.SeederUtils;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Component
@Order(4)
@RequiredArgsConstructor
public class PontoColetaSeeder implements CommandLineRunner {

    private final PontoColetaRepository pontoColetaRepository;
    private final ContatoRepository contatoRepository;
    private final BairroRepository bairroRepository;
    private final MaterialRepository materialRepository;

    @Override
    @Transactional
    public void run(String @NonNull ... args) throws Exception {
        Map<String, Bairro> bairrosPorSlug = SeederUtils.indexBy(bairroRepository.findAll(), Bairro::getSlug);
        Map<String, Material> materiaisPorSlug = SeederUtils.indexBy(materialRepository.findAll(), Material::getSlug);
        Map<String, PontoColeta> pontosPorSlug = SeederUtils.indexBy(pontoColetaRepository.findAll(), PontoColeta::getSlug);

        GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
        JsonNode pontosJson = SeederUtils.readJsonTree("data/pontos-coleta.json");
        Set<String> slugsNoJson = new HashSet<>();

        for (JsonNode node : pontosJson) {
            String slug = node.path("id").asString();
            slugsNoJson.add(slug);
            PontoColeta ponto = pontosPorSlug.get(slug);
            boolean novo = ponto == null;
            boolean alterado = novo;

            if (novo) {
                String bairroNome = node.path("bairro").asString();
                String bairroSlug = SlugUtils.toSlug(bairroNome);
                Bairro bairroSede = bairrosPorSlug.get(bairroSlug);
                if (bairroSede == null) {
                    throw new IllegalStateException("Bairro sede não encontrado para ponto de coleta " + slug + ": " + bairroNome);
                }

                double latitude = node.path("latitude").asDouble();
                double longitude = node.path("longitude").asDouble();
                Point coordenadas = geometryFactory.createPoint(new Coordinate(longitude, latitude));
                coordenadas.setSRID(4326);

                ponto = new PontoColeta();
                ponto.setSlug(slug);
                ponto.setNome(node.path("nome").asString());
                ponto.setEndereco(node.path("endereco").asString());
                ponto.setHorario(node.path("horario").asString());
                ponto.setUrlImagem(node.path("urlImg").asString());
                ponto.setObservacoes(blankToNull(node.path("observacoes").asString("")));
                ponto.setCoordenadas(coordenadas);
                ponto.setBairro(bairroSede);
                ponto.setContato(criarContato(node));
            } else if (ponto.getContato() == null) {
                ponto.setContato(criarContato(node));
                alterado = true;
            }

            for (JsonNode bairroProxNode : node.path("bairrosProximos")) {
                String bairroProxSlug = bairroProxNode.asString();
                Bairro bairroProx = bairrosPorSlug.get(bairroProxSlug);
                if (bairroProx == null) {
                    throw new IllegalStateException("Bairro próximo não encontrado para ponto " + slug + ": " + bairroProxSlug);
                }
                if (ponto.getBairrosProximos().add(bairroProx)) {
                    alterado = true;
                }
            }

            for (JsonNode materialNode : node.path("materiaisAceitos")) {
                String materialSlug = materialNode.asString();
                Material material = materiaisPorSlug.get(materialSlug);
                if (material == null) {
                    throw new IllegalStateException("Material não encontrado para ponto " + slug + ": " + materialSlug);
                }
                if (ponto.getMateriaisAceitos().add(material)) {
                    alterado = true;
                }
            }

            if (alterado) {
                PontoColeta salvo = pontoColetaRepository.save(ponto);
                pontosPorSlug.put(slug, salvo);
            }
        }

        for (PontoColeta existente : pontosPorSlug.values()) {
            if (!slugsNoJson.contains(existente.getSlug())) {
                Contato contato = existente.getContato();
                pontoColetaRepository.delete(existente);
                pontoColetaRepository.flush();
                if (contato != null) {
                    contatoRepository.delete(contato);
                }
            }
        }
    }

    private Contato criarContato(JsonNode pontoNode) {
        JsonNode contatoNode = pontoNode.path("contato");
        Contato contato = new Contato();
        contato.setEmail(blankToNull(contatoNode.path("email").asString("")));
        contato.setTelefone(blankToNull(contatoNode.path("telefone").asString("")));
        contato.setInstagram(blankToNull(contatoNode.path("instagram").asString("")));
        return contatoRepository.save(contato);
    }

    private static String blankToNull(String value) {
        String trimmed = value == null ? "" : value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
