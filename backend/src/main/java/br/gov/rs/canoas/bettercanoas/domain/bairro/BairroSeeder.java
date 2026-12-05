package br.gov.rs.canoas.bettercanoas.domain.bairro;

import br.gov.rs.canoas.bettercanoas.domain.regiao.Regiao;
import br.gov.rs.canoas.bettercanoas.domain.regiao.RegiaoRepository;
import br.gov.rs.canoas.bettercanoas.domain.shared.SeederUtils;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.geom.PrecisionModel;
import org.locationtech.jts.io.geojson.GeoJsonReader;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Component
@Order(1)
@RequiredArgsConstructor
public class BairroSeeder implements CommandLineRunner {

    private final BairroRepository bairroRepository;
    private final RegiaoRepository regiaoRepository;
    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional
    public void run(String @NonNull ... args) throws Exception {
        Map<String, Regiao> regiaoPorBairroSlug = carregarRegioesPorBairro();
        carregarBairrosDoGeoJson(regiaoPorBairroSlug);

        bairroRepository.flush();

        // Insere os bosses com nomes próprios dos bairros principais
        jdbcTemplate.execute("""
            INSERT INTO inimigo (nome, hp_max, hp_atual, bairro_id, status_id) VALUES
               ('EntulhoSauro', 1500, 1500, (SELECT id FROM bairro WHERE nome = 'Mathias Velho'), (SELECT id FROM status WHERE nome = 'ATIVO')),
               ('Monstro do Plástico', 2000, 2000, (SELECT id FROM bairro WHERE nome = 'Guajuviras'), (SELECT id FROM status WHERE nome = 'ATIVO')),
               ('Kraken dos Entulhos', 1200, 1200, (SELECT id FROM bairro WHERE nome = 'Niterói'), (SELECT id FROM status WHERE nome = 'ATIVO')),
               ('Lord Pneu', 1000, 1000, (SELECT id FROM bairro WHERE nome = 'Centro'), (SELECT id FROM status WHERE nome = 'ATIVO')),
               ('Fumaça Negra', 1300, 1300, (SELECT id FROM bairro WHERE nome = 'Harmonia'), (SELECT id FROM status WHERE nome = 'ATIVO'))
            ON CONFLICT (nome) DO NOTHING;
        """);

        // Garante um boss para cada bairro que ainda não possui um
        jdbcTemplate.execute("""
            INSERT INTO inimigo (nome, hp_max, hp_atual, bairro_id, status_id)
            SELECT
                CONCAT('Boss de ', b.nome),
                1000,
                1000,
                b.id,
                s.id
            FROM bairro b
            CROSS JOIN (
                SELECT id FROM status WHERE nome = 'ATIVO'
            ) s
            WHERE NOT EXISTS (
                SELECT 1
                FROM inimigo i
                WHERE i.bairro_id = b.id
            )
            ON CONFLICT (nome) DO NOTHING;
        """);
    }

    private Map<String, Regiao> carregarRegioesPorBairro() throws Exception {
        Map<String, Regiao> regioesPorNome = SeederUtils.indexBy(regiaoRepository.findAll(), Regiao::getNome);
        Map<String, Regiao> regiaoPorBairroSlug = new HashMap<>();

        JsonNode bairrosJson = SeederUtils.readJsonTree("data/bairros.json");
        for (JsonNode bairroNode : bairrosJson) {
            String slug = bairroNode.path("id").asString();
            String regiaoNome = bairroNode.path("regiao").asString("");
            if (slug.isBlank() || regiaoNome.isBlank()) {
                continue;
            }

            Regiao regiao = regioesPorNome.get(regiaoNome);
            if (regiao == null) {
                regiao = new Regiao();
                regiao.setNome(regiaoNome);
                regiao = regiaoRepository.save(regiao);
                regioesPorNome.put(regiaoNome, regiao);
            }
            regiaoPorBairroSlug.put(slug, regiao);
        }
        return regiaoPorBairroSlug;
    }

    private void carregarBairrosDoGeoJson(Map<String, Regiao> regiaoPorBairroSlug) throws Exception {
        GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
        GeoJsonReader geoJsonReader = new GeoJsonReader(geometryFactory);
        JsonNode features = SeederUtils.readJsonTree("data/bairros.geojson").get("features");

        for (JsonNode feature : features) {
            String geomType = feature.path("geometry").path("type").asString("");
            if (!"Polygon".equals(geomType) && !"MultiPolygon".equals(geomType)) {
                continue;
            }

            JsonNode properties = feature.path("properties");
            String nome = properties.path("name").asString("");
            if (nome.isBlank()) {
                continue;
            }

            String slug = SlugUtils.toSlug(nome);
            String codigoIbgeRaw = properties.path("IBGE:GEOCODIGO").asString("");
            String codigoIbge = codigoIbgeRaw.isBlank() ? null : codigoIbgeRaw;
            Regiao regiao = regiaoPorBairroSlug.get(slug);

            String geometryJson = feature.get("geometry").toString();
            Geometry geom = geoJsonReader.read(geometryJson);
            MultiPolygon multiPolygon;
            if (geom instanceof Polygon polygon) {
                multiPolygon = geometryFactory.createMultiPolygon(new Polygon[]{polygon});
            } else {
                multiPolygon = (MultiPolygon) geom;
            }
            multiPolygon.setSRID(4326);

            Bairro existente = bairroRepository.findBySlug(slug)
                    .or(() -> bairroRepository.findByNome(nome))
                    .orElse(null);

            if (existente == null) {
                Bairro bairro = new Bairro();
                bairro.setSlug(slug);
                bairro.setNome(nome);
                bairro.setCodigoIbge(codigoIbge);
                bairro.setPoligono(multiPolygon);
                bairro.setRegiao(regiao);
                bairroRepository.save(bairro);
            } else {
                boolean alterado = false;
                if (!Objects.equals(existente.getSlug(), slug)) {
                    existente.setSlug(slug);
                    alterado = true;
                }
                if (!Objects.equals(existente.getCodigoIbge(), codigoIbge)) {
                    existente.setCodigoIbge(codigoIbge);
                    alterado = true;
                }
                if (regiao != null && (existente.getRegiao() == null || !Objects.equals(existente.getRegiao().getId(), regiao.getId()))) {
                    existente.setRegiao(regiao);
                    alterado = true;
                }
                if (alterado) {
                    bairroRepository.save(existente);
                }
            }
        }
    }
}