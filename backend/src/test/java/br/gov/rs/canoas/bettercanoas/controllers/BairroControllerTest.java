package br.gov.rs.canoas.bettercanoas.controllers;

import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroDTO;
import br.gov.rs.canoas.bettercanoas.domain.regiao.RegiaoDTO;
import br.gov.rs.canoas.bettercanoas.domain.user.UserRepository;
import br.gov.rs.canoas.bettercanoas.infra.exception.BairroNotFoundException;
import br.gov.rs.canoas.bettercanoas.infra.exception.GlobalExceptionHandler;
import br.gov.rs.canoas.bettercanoas.infra.security.SecurityConfigurations;
import br.gov.rs.canoas.bettercanoas.infra.security.SecurityFilter;
import br.gov.rs.canoas.bettercanoas.infra.security.TokenService;
import br.gov.rs.canoas.bettercanoas.services.BairroService;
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
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@SpringBootTest(
        classes = BairroControllerTest.TestApp.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "cors.allowed-origins=http://localhost:5173",
                "api.security.token.secret=test-secret",
                "spring.ai.google.genai.api-key=dummy"
        }
)
class BairroControllerTest {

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
            BairroController.class
    })
    static class TestApp {}

    @LocalServerPort
    int port;

    @MockitoBean UserRepository userRepository;
    @MockitoBean BairroService bairroService;

    @Test
    void shouldAllowPublicGetAllBairrosWithoutJwt() throws Exception {
        BairroDTO dto = new BairroDTO(
                1L,
                "centro",
                "43046060501",
                "Centro",
                new RegiaoDTO("Centro"),
                List.of("Seg"),
                Map.of("Seg", List.of("Manhã")),
                List.of("Seg", "Ter"),
                Map.of("Seg", List.of("Noturno"), "Ter", List.of("Noturno"))
        );
        when(bairroService.findAll()).thenReturn(List.of(dto));

        HttpResponse<String> response = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:" + port + "/api/v1/bairros"))
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );

        assertEquals(HttpStatus.OK.value(), response.statusCode());
        assertTrue(response.body().contains("\"slug\":\"centro\""));
        assertTrue(response.body().contains("\"nome\":\"Centro\""));
        assertTrue(response.body().contains("\"regiao\":{\"nome\":\"Centro\"}"));
        assertTrue(response.body().contains("\"diasSeletiva\":[\"Seg\"]"));
        assertTrue(response.body().contains("\"turnoSeletiva\":{\"Seg\":[\"Manhã\"]}"));
        assertTrue(response.body().contains("\"diasOrganica\":[\"Seg\",\"Ter\"]"));
    }

    @Test
    void shouldReturnBairroBySlugWithoutJwtOr404WhenNotFound() throws Exception {
        BairroDTO dto = new BairroDTO(
                5L,
                "industrial",
                "43046060505",
                "Industrial",
                new RegiaoDTO("Quadrante Noroeste"),
                List.of(),
                Map.of(),
                List.of(),
                Map.of()
        );
        when(bairroService.findBySlug("industrial")).thenReturn(dto);
        when(bairroService.findBySlug("inexistente"))
                .thenThrow(new BairroNotFoundException("inexistente"));

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> okResp = client.send(
                HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:" + port + "/api/v1/bairros/industrial"))
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(HttpStatus.OK.value(), okResp.statusCode());
        assertTrue(okResp.body().contains("\"slug\":\"industrial\""));
        assertTrue(okResp.body().contains("\"diasSeletiva\":[]"));
        assertTrue(okResp.body().contains("\"turnoSeletiva\":{}"));

        HttpResponse<String> notFoundResp = client.send(
                HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:" + port + "/api/v1/bairros/inexistente"))
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(HttpStatus.NOT_FOUND.value(), notFoundResp.statusCode());
        assertTrue(notFoundResp.body().contains("Bairro não encontrado"));
    }
}
