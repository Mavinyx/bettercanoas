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

import java.util.Map;

@Component
@Order(4)
@RequiredArgsConstructor
public class PontoColetaSeeder implements CommandLineRunner {

    private final PontoColetaRepository pontoColetaRepository;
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

        for (JsonNode node : pontosJson) {
            String slug = node.path("id").asString();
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
                ponto.setCoordenadas(coordenadas);
                ponto.setBairro(bairroSede);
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
    }
}
