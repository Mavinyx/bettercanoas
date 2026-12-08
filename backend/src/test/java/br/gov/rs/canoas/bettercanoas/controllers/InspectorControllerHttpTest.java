package br.gov.rs.canoas.bettercanoas.controllers;

import br.gov.rs.canoas.bettercanoas.domain.report.CategoriaLixo;
import br.gov.rs.canoas.bettercanoas.domain.report.InspectorImagePayload;
import br.gov.rs.canoas.bettercanoas.domain.report.InspectorMapItemDTO;
import br.gov.rs.canoas.bettercanoas.domain.report.InspectorReportDetailDTO;
import br.gov.rs.canoas.bettercanoas.domain.report.InspectorReportSummaryDTO;
import br.gov.rs.canoas.bettercanoas.domain.report.InspectorReportUserDTO;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusDenuncia;
import br.gov.rs.canoas.bettercanoas.domain.user.Papel;
import br.gov.rs.canoas.bettercanoas.domain.user.Role;
import br.gov.rs.canoas.bettercanoas.domain.user.User;
import br.gov.rs.canoas.bettercanoas.domain.user.UserRepository;
import br.gov.rs.canoas.bettercanoas.infra.exception.DenunciaNotFoundException;
import br.gov.rs.canoas.bettercanoas.infra.exception.GlobalExceptionHandler;
import br.gov.rs.canoas.bettercanoas.infra.security.SecurityConfigurations;
import br.gov.rs.canoas.bettercanoas.infra.security.SecurityFilter;
import br.gov.rs.canoas.bettercanoas.infra.security.TokenService;
import br.gov.rs.canoas.bettercanoas.services.InspectorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@SpringBootTest(
        classes = InspectorControllerHttpTest.TestApp.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "api.security.token.secret=test-secret",
                "spring.ai.google.genai.api-key=dummy"
        }
)
class InspectorControllerHttpTest {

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
            InspectorController.class
    })
    static class TestApp {}

    @LocalServerPort
    int port;

    @MockitoBean UserRepository userRepository;
    @MockitoBean InspectorService inspectorService;

    @Autowired TokenService tokenService;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    private String tokenFor(String login, Role role) {
        User user = new User(login, "hash", login, Set.of(new Papel(role.getAuthority())));
        when(userRepository.findByLogin(login)).thenReturn(user);
        return tokenService.generateToken(user);
    }

    private HttpResponse<String> get(String path, String jwt) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .GET();
        if (jwt != null) {
            builder.header("Authorization", "Bearer " + jwt);
        }
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> patch(String path, String jsonBody, String jwt) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(jsonBody));
        if (jwt != null) {
            builder.header("Authorization", "Bearer " + jwt);
        }
        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void deveRetornar401ParaUsuarioNaoAutenticado() throws Exception {
        assertEquals(HttpStatus.UNAUTHORIZED.value(), get("/api/v1/inspector/map", null).statusCode());
        assertEquals(HttpStatus.UNAUTHORIZED.value(), get("/api/v1/inspector/reports", null).statusCode());
        assertEquals(HttpStatus.UNAUTHORIZED.value(), get("/api/v1/inspector/reports/1", null).statusCode());
        assertEquals(HttpStatus.UNAUTHORIZED.value(), get("/api/v1/inspector/reports/1/image", null).statusCode());
        assertEquals(HttpStatus.UNAUTHORIZED.value(), patch("/api/v1/inspector/reports/1/status", "{\"status\":\"CLEANED\"}", null).statusCode());
    }

    @Test
    void deveRetornar403ParaUsuarioComApenasRolePlayer() throws Exception {
        String playerJwt = tokenFor("player1", Role.PLAYER);

        assertEquals(HttpStatus.FORBIDDEN.value(), get("/api/v1/inspector/map", playerJwt).statusCode());
        assertEquals(HttpStatus.FORBIDDEN.value(), get("/api/v1/inspector/reports", playerJwt).statusCode());
        assertEquals(HttpStatus.FORBIDDEN.value(), get("/api/v1/inspector/reports/1", playerJwt).statusCode());
        assertEquals(HttpStatus.FORBIDDEN.value(), get("/api/v1/inspector/reports/1/image", playerJwt).statusCode());
        assertEquals(HttpStatus.FORBIDDEN.value(), patch("/api/v1/inspector/reports/1/status", "{\"status\":\"CLEANED\"}", playerJwt).statusCode());
    }

    @Test
    void devePermitirAcessoParaRoleInspectorERoleAdmin() throws Exception {
        String inspectorJwt = tokenFor("inspetor1", Role.INSPECTOR);
        String adminJwt = tokenFor("admin1", Role.ADMIN);

        when(inspectorService.getMapReports(any())).thenReturn(List.of(
                new InspectorMapItemDTO(1, -29.91, -51.18, StatusDenuncia.VALIDATED, CategoriaLixo.ENTULHO, 3, "Centro")
        ));
        when(inspectorService.getReports(any(), any())).thenReturn(new PageImpl<>(
                List.of(new InspectorReportSummaryDTO(1, StatusDenuncia.VALIDATED, LocalDateTime.now(), "Rua A, 10", CategoriaLixo.ENTULHO, 3, 100, -29.91, -51.18)),
                PageRequest.of(0, 20),
                1
        ));

        HttpResponse<String> mapResp = get("/api/v1/inspector/map", inspectorJwt);
        assertEquals(HttpStatus.OK.value(), mapResp.statusCode());
        assertTrue(mapResp.body().contains("\"bairro\":\"Centro\""));

        HttpResponse<String> listResp = get("/api/v1/inspector/reports", adminJwt);
        assertEquals(HttpStatus.OK.value(), listResp.statusCode());
        assertTrue(listResp.body().contains("\"endereco\":\"Rua A, 10\""));
    }

    @Test
    void deveRetornar404ParaDenunciaOuImagemInexistente() throws Exception {
        String inspectorJwt = tokenFor("inspetor1", Role.INSPECTOR);
        when(inspectorService.getReportDetail(999L)).thenThrow(new DenunciaNotFoundException(999L));
        when(inspectorService.getReportImage(999L)).thenThrow(new DenunciaNotFoundException(999L));

        assertEquals(HttpStatus.NOT_FOUND.value(), get("/api/v1/inspector/reports/999", inspectorJwt).statusCode());
        assertEquals(HttpStatus.NOT_FOUND.value(), get("/api/v1/inspector/reports/999/image", inspectorJwt).statusCode());
    }

    @Test
    void deveRetornarImagemComContentTypeAdequado() throws Exception {
        String inspectorJwt = tokenFor("inspetor1", Role.INSPECTOR);
        byte[] fakeJpeg = new byte[]{1, 2, 3, 4};
        when(inspectorService.getReportImage(1L)).thenReturn(
                new InspectorImagePayload(new ByteArrayResource(fakeJpeg), MediaType.IMAGE_JPEG)
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/v1/inspector/reports/1/image"))
                .header("Authorization", "Bearer " + inspectorJwt)
                .GET()
                .build();
        HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());

        assertEquals(HttpStatus.OK.value(), response.statusCode());
        assertEquals("image/jpeg", response.headers().firstValue("Content-Type").orElse(""));
        assertEquals(4, response.body().length);
    }

    @Test
    void deveAtualizarStatusERejeitarStatusInvalido() throws Exception {
        String inspectorJwt = tokenFor("inspetor1", Role.INSPECTOR);
        InspectorReportDetailDTO updated = new InspectorReportDetailDTO(
                1,
                "/api/v1/inspector/reports/1/image",
                "Rua A, 10",
                -29.91,
                -51.18,
                CategoriaLixo.ENTULHO,
                3,
                "Entulho",
                StatusDenuncia.CLEANED,
                LocalDateTime.now(),
                new InspectorReportUserDTO(1L, "player1", "Player"),
                100,
                null
        );
        when(inspectorService.updateStatus(eq(1L), eq(StatusDenuncia.CLEANED))).thenReturn(updated);

        HttpResponse<String> okResp = patch("/api/v1/inspector/reports/1/status", "{\"status\":\"CLEANED\"}", inspectorJwt);
        assertEquals(HttpStatus.OK.value(), okResp.statusCode());
        assertTrue(okResp.body().contains("\"status\":\"CLEANED\""));

        HttpResponse<String> invalidEnumResp = patch("/api/v1/inspector/reports/1/status", "{\"status\":\"INVALIDO\"}", inspectorJwt);
        assertEquals(HttpStatus.BAD_REQUEST.value(), invalidEnumResp.statusCode());
    }
}
