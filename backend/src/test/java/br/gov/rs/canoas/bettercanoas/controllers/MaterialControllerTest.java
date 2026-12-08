package br.gov.rs.canoas.bettercanoas.controllers;

import br.gov.rs.canoas.bettercanoas.domain.material.MaterialDTO;
import br.gov.rs.canoas.bettercanoas.domain.user.UserRepository;
import br.gov.rs.canoas.bettercanoas.infra.exception.GlobalExceptionHandler;
import br.gov.rs.canoas.bettercanoas.infra.exception.MaterialNotFoundException;
import br.gov.rs.canoas.bettercanoas.infra.security.SecurityConfigurations;
import br.gov.rs.canoas.bettercanoas.infra.security.SecurityFilter;
import br.gov.rs.canoas.bettercanoas.infra.security.TokenService;
import br.gov.rs.canoas.bettercanoas.services.MaterialService;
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
        classes = MaterialControllerTest.TestApp.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "cors.allowed-origins=http://localhost:5173",
                "api.security.token.secret=test-secret",
                "spring.ai.google.genai.api-key=dummy"
        }
)
class MaterialControllerTest {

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
            MaterialController.class
    })
    static class TestApp {}

    @LocalServerPort
    int port;

    @MockitoBean UserRepository userRepository;
    @MockitoBean MaterialService materialService;

    @Test
    void shouldAllowPublicGetAllMateriaisWithoutJwt() throws Exception {
        MaterialDTO dto = new MaterialDTO(
                4,
                "plastico",
                "Plásticos e Isopor",
                "Doméstico",
                "Reciclável",
                "https://images.unsplash.com/photo-1605600659908-0ef719419d41?auto=format&fit=crop&w=640&q=80",
                "Higienize as embalagens e coloque na coleta seletiva.",
                "Vermelho",
                "#F44336",
                List.of("plastico", "garrafa pet")
        );
        when(materialService.findAll()).thenReturn(List.of(dto));

        HttpResponse<String> response = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:" + port + "/api/v1/materiais"))
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );

        assertEquals(HttpStatus.OK.value(), response.statusCode());
        assertTrue(response.body().contains("\"slug\":\"plastico\""));
        assertTrue(response.body().contains("\"nome\":\"Plásticos e Isopor\""));
        assertTrue(response.body().contains("\"corLixeira\":\"Vermelho\""));
        assertTrue(response.body().contains("\"corHex\":\"#F44336\""));
        assertTrue(response.body().contains("\"palavrasChave\":[\"plastico\",\"garrafa pet\"]"));
    }

    @Test
    void shouldReturnMaterialBySlugWithoutJwtOr404WhenNotFound() throws Exception {
        MaterialDTO dto = new MaterialDTO(
                5,
                "vidro",
                "Vidros e Garrafas",
                "Doméstico",
                "Reciclável",
                "https://images.unsplash.com/photo-1550989460-0adf9ea622e2?auto=format&fit=crop&w=640&q=80",
                "Embale bem cacos para evitar acidentes.",
                "Verde",
                "#4CAF50",
                List.of("vidro", "garrafa de vidro")
        );
        when(materialService.findBySlug("vidro")).thenReturn(dto);
        when(materialService.findBySlug("inexistente"))
                .thenThrow(new MaterialNotFoundException("inexistente"));

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> okResp = client.send(
                HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:" + port + "/api/v1/materiais/vidro"))
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(HttpStatus.OK.value(), okResp.statusCode());
        assertTrue(okResp.body().contains("\"slug\":\"vidro\""));
        assertTrue(okResp.body().contains("\"urlImagem\":\"https://images.unsplash.com/photo-1550989460-0adf9ea622e2?auto=format&fit=crop&w=640&q=80\""));

        HttpResponse<String> notFoundResp = client.send(
                HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:" + port + "/api/v1/materiais/inexistente"))
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(HttpStatus.NOT_FOUND.value(), notFoundResp.statusCode());
        assertTrue(notFoundResp.body().contains("Material não encontrado"));
    }
}
