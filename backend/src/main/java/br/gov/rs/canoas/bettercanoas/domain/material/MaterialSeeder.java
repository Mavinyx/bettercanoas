package br.gov.rs.canoas.bettercanoas.domain.material;

import br.gov.rs.canoas.bettercanoas.domain.shared.SeederUtils;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;

import java.util.Map;

@Component
@Order(3)
@RequiredArgsConstructor
public class MaterialSeeder implements CommandLineRunner {

    private final MaterialRepository materialRepository;
    private final PalavraChaveRepository palavraChaveRepository;

    @Override
    @Transactional
    public void run(String @NonNull ... args) throws Exception {
        Map<String, PalavraChave> palavrasPorNome = SeederUtils.indexBy(palavraChaveRepository.findAll(), PalavraChave::getNome);
        Map<String, Material> materiaisPorSlug = SeederUtils.indexBy(materialRepository.findAll(), Material::getSlug);

        JsonNode materiaisJson = SeederUtils.readJsonTree("data/materiais.json");
        for (JsonNode node : materiaisJson) {
            String slug = node.path("id").asString();
            Material material = materiaisPorSlug.get(slug);
            boolean novo = material == null;
            boolean alterado = novo;

            if (novo) {
                material = new Material();
                material.setSlug(slug);
                material.setNome(node.path("titulo").asString());
                material.setOrigem(node.path("origem").asString());
                material.setComposicao(node.path("composicao").asString());
                material.setCorLixeira(node.path("corLixeira").asString());
                material.setCorHex(node.path("corHex").asString());
                material.setOrientacao(node.path("orientacao").asString());
            }

            String urlImg = node.path("urlImg").asString("");
            if (!urlImg.isEmpty() && !urlImg.equals(material.getUrlImagem())) {
                material.setUrlImagem(urlImg);
                alterado = true;
            }

            for (JsonNode kwNode : node.path("keywords")) {
                String kwNome = kwNode.asString("").trim();
                if (kwNome.isEmpty()) {
                    continue;
                }
                PalavraChave palavra = palavrasPorNome.get(kwNome);
                if (palavra == null) {
                    palavra = new PalavraChave();
                    palavra.setNome(kwNome);
                    palavra = palavraChaveRepository.save(palavra);
                    palavrasPorNome.put(kwNome, palavra);
                }
                if (material.getPalavrasChave().add(palavra)) {
                    alterado = true;
                }
            }

            if (alterado) {
                Material salvo = materialRepository.save(material);
                materiaisPorSlug.put(slug, salvo);
            }
        }
    }
}
