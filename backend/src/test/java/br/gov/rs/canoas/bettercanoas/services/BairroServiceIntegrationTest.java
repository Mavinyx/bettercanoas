package br.gov.rs.canoas.bettercanoas.services;

import br.gov.rs.canoas.bettercanoas.domain.bairro.Bairro;
import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroDTO;
import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroReportDTO;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "ai.provider.api-key=test-key")
@Transactional
class BairroServiceIntegrationTest {

    private static final GeometryFactory GEOMETRY_FACTORY =
            new GeometryFactory(new PrecisionModel(), 4326);

    @Autowired
    private BairroService bairroService;

    @Test
    void deveEncontrarBairroParaCoordenadaDentroDeCanoas() {
        Point pontoCentroCanoas = GEOMETRY_FACTORY.createPoint(new Coordinate(-51.1836, -29.9177));

        Optional<Bairro> bairro = bairroService.findByPonto(pontoCentroCanoas);

        assertTrue(bairro.isPresent());
    }

    @Test
    void deveRetornarVazioParaCoordenadasForaDeCanoas() {
        Point pontoPortoAlegre = GEOMETRY_FACTORY.createPoint(new Coordinate(-51.2177, -30.0346));
        Point pontoZeroZero = GEOMETRY_FACTORY.createPoint(new Coordinate(0.0, 0.0));

        assertTrue(bairroService.findByPonto(pontoPortoAlegre).isEmpty());
        assertTrue(bairroService.findByPonto(pontoZeroZero).isEmpty());
    }

    @Test
    void deveListarBairrosPublicosOrdenadosAlfabeticamenteComColetasEBairroSemColeta() {
        List<BairroDTO> bairros = bairroService.findAll();

        assertFalse(bairros.isEmpty());
        for (int i = 1; i < bairros.size(); i++) {
            assertTrue(
                    bairros.get(i - 1).nome().compareToIgnoreCase(bairros.get(i).nome()) <= 0,
                    "Bairros devem estar ordenados alfabeticamente por nome"
            );
        }

        BairroDTO industrial = bairroService.findBySlug("industrial");
        assertEquals("Industrial", industrial.nome());
        assertEquals(List.of(), industrial.diasSeletiva());
        assertEquals(Map.of(), industrial.turnoSeletiva());
        assertEquals(List.of(), industrial.diasOrganica());
        assertEquals(Map.of(), industrial.turnoOrganica());

        BairroDTO mathias = bairroService.findBySlug("mathias-velho");
        assertEquals(List.of("Ter", "Qua", "Qui", "Sex"), mathias.diasSeletiva());
        assertEquals(List.of("Manhã", "Tarde"), mathias.turnoSeletiva().get("Ter"));
        assertEquals(List.of("Seg", "Qua", "Sex"), mathias.diasOrganica());
        assertEquals(List.of("Diurno", "Noturno"), mathias.turnoOrganica().get("Seg"));
    }

    @Test
    void deveListarBairrosParaDenunciasComInimigo() {
        List<BairroReportDTO> bairros = bairroService.findAllForReport();

        assertFalse(bairros.isEmpty());
        assertTrue(bairros.stream().allMatch(b -> b.inimigo() != null && b.id() != null));
        assertNotNull(bairros.get(0).nome());
    }
}
