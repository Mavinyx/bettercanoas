package br.gov.rs.canoas.bettercanoas.services;

import br.gov.rs.canoas.bettercanoas.domain.bairro.Bairro;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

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
}
