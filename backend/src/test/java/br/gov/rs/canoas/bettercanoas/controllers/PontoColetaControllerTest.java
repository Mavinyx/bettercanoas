package br.gov.rs.canoas.bettercanoas.controllers;

import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroResumoDTO;
import br.gov.rs.canoas.bettercanoas.domain.pontocoleta.ContatoDTO;
import br.gov.rs.canoas.bettercanoas.domain.pontocoleta.PontoColetaDTO;
import br.gov.rs.canoas.bettercanoas.domain.user.UserRepository;
import br.gov.rs.canoas.bettercanoas.infra.exception.GlobalExceptionHandler;
import br.gov.rs.canoas.bettercanoas.infra.exception.PontoColetaNotFoundException;
import br.gov.rs.canoas.bettercanoas.infra.security.SecurityConfigurations;
import br.gov.rs.canoas.bettercanoas.infra.security.SecurityFilter;
import br.gov.rs.canoas.bettercanoas.infra.security.TokenService;
import br.gov.rs.canoas.bettercanoas.services.PontoColetaService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@SpringBootTest(
        classes = PontoColetaControllerTest.TestApp.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "cors.allowed-origins=http://localhost:5173",
                "api.security.token.secret=test-secret",
                "spring.ai.google.genai.api-key=dummy"
        }
)
class PontoColetaControllerTest {

    @SpringBootConfiguration
    @EnableAutoConfiguration(exclude = {
            DataSourceAutoConfiguration.class,
            HibernateJpaAutoConfiguration.class
    })
    @Import({
            SecurityConfigurations.class,
            SecurityFilter.class,
            TokenService.class,
            GlobalExceptionHandler.class,
            PontoColetaController.class
    })
    static class TestApp {}

    @LocalServerPort
    int port;

    @MockitoBean UserRepository userRepository;
    @MockitoBean PontoColetaService pontoColetaService;

    @Test
    void shouldAllowPublicGetAllPontosColetaWithoutJwt() throws Exception {
        PontoColetaDTO dto = new PontoColetaDTO(
                1,
                "ecoponto-mathias-velho",
                "Ecoponto Espumoso",
                "Rua Espumoso, 315",
                "Segunda a sexta, das 08h às 12h",
                "Observação teste",
                "../assets/ecopontos/ecoponto-espumoso.png",
                -29.897662753950552,
                -51.22349348762837,
                new BairroResumoDTO("mathias-velho", "Mathias Velho"),
                List.of("mathias-velho", "sao-luis"),
                List.of("entulho-obra", "madeira"),
                new ContatoDTO("contato@canoas.rs.gov.br", "(51) 3425-7600", "@canoas")
        );
        when(pontoColetaService.findAll(null, null)).thenReturn(List.of(dto));

        HttpResponse<String> response = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:" + port + "/api/v1/pontos-coleta"))
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );

        assertEquals(HttpStatus.OK.value(), response.statusCode());
        assertTrue(response.body().contains("\"slug\":\"ecoponto-mathias-velho\""));
        assertTrue(response.body().contains("\"latitude\":-29.897662753950552"));
        assertTrue(response.body().contains("\"longitude\":-51.22349348762837"));
        assertTrue(response.body().contains("\"bairrosProximos\":[\"mathias-velho\",\"sao-luis\"]"));
        assertTrue(response.body().contains("\"materiaisAceitos\":[\"entulho-obra\",\"madeira\"]"));
        assertTrue(response.body().contains("\"email\":\"contato@canoas.rs.gov.br\""));
    }

    @Test
    void shouldForwardFilterParamsToService() throws Exception {
        when(pontoColetaService.findAll("mathias-velho", "madeira")).thenReturn(List.of());

        HttpResponse<String> response = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:" + port + "/api/v1/pontos-coleta?bairro=mathias-velho&material=madeira"))
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );

        assertEquals(HttpStatus.OK.value(), response.statusCode());
        assertEquals("[]", response.body());
    }

    @Test
    void shouldReturnPontoColetaBySlugOr404WhenNotFound() throws Exception {
        PontoColetaDTO dto = new PontoColetaDTO(
                1,
                "ecoponto-mathias-velho",
                "Ecoponto Espumoso",
                "Rua Espumoso, 315",
                "Segunda a sexta, das 08h às 12h",
                null,
                "../assets/ecopontos/ecoponto-espumoso.png",
                -29.897662753950552,
                -51.22349348762837,
                new BairroResumoDTO("mathias-velho", "Mathias Velho"),
                List.of("mathias-velho"),
                List.of("madeira"),
                new ContatoDTO(null, null, null)
        );
        when(pontoColetaService.findBySlug("ecoponto-mathias-velho")).thenReturn(dto);
        when(pontoColetaService.findBySlug("inexistente"))
                .thenThrow(new PontoColetaNotFoundException("inexistente"));

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> okResp = client.send(
                HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:" + port + "/api/v1/pontos-coleta/ecoponto-mathias-velho"))
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(HttpStatus.OK.value(), okResp.statusCode());
        assertTrue(okResp.body().contains("\"slug\":\"ecoponto-mathias-velho\""));

        HttpResponse<String> notFoundResp = client.send(
                HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:" + port + "/api/v1/pontos-coleta/inexistente"))
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(HttpStatus.NOT_FOUND.value(), notFoundResp.statusCode());
        assertTrue(notFoundResp.body().contains("Ponto de coleta não encontrado"));
    }
}
