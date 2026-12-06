package br.gov.rs.canoas.bettercanoas.controllers;

import br.gov.rs.canoas.bettercanoas.domain.ai.AiAnalysisResult;
import br.gov.rs.canoas.bettercanoas.domain.bairro.Bairro;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.Inimigo;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusInimigo;
import br.gov.rs.canoas.bettercanoas.domain.user.Papel;
import br.gov.rs.canoas.bettercanoas.domain.user.Role;
import br.gov.rs.canoas.bettercanoas.domain.user.User;
import br.gov.rs.canoas.bettercanoas.domain.user.UserRepository;
import br.gov.rs.canoas.bettercanoas.infra.exception.GlobalExceptionHandler;
import br.gov.rs.canoas.bettercanoas.infra.security.SecurityConfigurations;
import br.gov.rs.canoas.bettercanoas.infra.security.SecurityFilter;
import br.gov.rs.canoas.bettercanoas.infra.security.TokenService;
import br.gov.rs.canoas.bettercanoas.services.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(
        classes = ReportUploadCorsTest.TestApp.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "cors.allowed-origins=http://localhost:5173",
                "spring.servlet.multipart.max-file-size=15MB",
                "spring.servlet.multipart.max-request-size=16MB",
                "server.tomcat.max-swallow-size=20MB",
                "api.security.token.secret=test-secret",
                "spring.ai.google.genai.api-key=dummy"
        }
)
class ReportUploadCorsTest {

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
            ReportController.class
    })
    static class TestApp {}

    @LocalServerPort
    int port;

    @MockitoBean UserRepository userRepository;
    @MockitoBean InimigoService inimigoService;
    @MockitoBean ReportService reportService;
    @MockitoBean FileStorageService fileStorageService;
    @MockitoBean ImageOptimizationService imageOptimizationService;
    @MockitoBean AiAnalysisService aiAnalysisService;
    @MockitoBean BairroService bairroService;

    @Autowired TokenService tokenService;

    @Test
    void shouldPreserveCorsHeadersOn6_5MbUploadAndOn16_5MbRejection() throws Exception {
        User user = new User("tester", "hash", "Tester", Set.of(new Papel(Role.PLAYER.getAuthority())));
        when(userRepository.findByLogin("tester")).thenReturn(user);
        String jwt = tokenService.generateToken(user);

        Bairro bairro = new Bairro();
        bairro.setId(1L);
        Inimigo inimigo = new Inimigo("Inimigo Teste", 500, 500, StatusInimigo.ATIVO, bairro);
        when(bairroService.findByPonto(any())).thenReturn(Optional.of(bairro));
        when(inimigoService.findByBairroId(1L)).thenReturn(Optional.of(inimigo));

        when(imageOptimizationService.optimize(any()))
                .thenReturn(new ImageOptimizationService.OptimizedImage(null, "lixo.jpg"));
        doThrow(new AiAnalysisService.AiUnavailableException(new RuntimeException("503")))
                .when(aiAnalysisService).analisarImagem(any());

        // 6.5 MB upload (within 15 MB limit) must reach controller and return 503 WITH CORS header
        HttpResponse<String> withinLimitResp = sendMultipart(jwt, new byte[6_500_000]);
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE.value(), withinLimitResp.statusCode());
        assertEquals("http://localhost:5173",
                withinLimitResp.headers().firstValue("Access-Control-Allow-Origin").orElse(null));

        // 16.5 MB upload (above 15 MB limit) must return 413 WITH CORS header (no socket reset)
        HttpResponse<String> overLimitResp = sendMultipart(jwt, new byte[16_500_000]);
        assertEquals(HttpStatus.CONTENT_TOO_LARGE.value(), overLimitResp.statusCode());
        assertEquals("http://localhost:5173",
                overLimitResp.headers().firstValue("Access-Control-Allow-Origin").orElse(null));
    }

    private HttpResponse<String> sendMultipart(String jwt, byte[] fileBytes) throws Exception {
        String boundary = "----BetterCanoasBoundary";
        byte[] head = ("--" + boundary + "\r\n" +
                "Content-Disposition: form-data; name=\"endereco\"\r\n\r\nRua Teste, 123\r\n" +
                "--" + boundary + "\r\n" +
                "Content-Disposition: form-data; name=\"latitude\"\r\n\r\n-29.9177\r\n" +
                "--" + boundary + "\r\n" +
                "Content-Disposition: form-data; name=\"longitude\"\r\n\r\n-51.1836\r\n" +
                "--" + boundary + "\r\n" +
                "Content-Disposition: form-data; name=\"imagem\"; filename=\"lixo.jpg\"\r\n" +
                "Content-Type: image/jpeg\r\n\r\n").getBytes();
        byte[] tail = ("\r\n--" + boundary + "--\r\n").getBytes();
        byte[] full = new byte[head.length + fileBytes.length + tail.length];
        System.arraycopy(head, 0, full, 0, head.length);
        System.arraycopy(fileBytes, 0, full, head.length, fileBytes.length);
        System.arraycopy(tail, 0, full, head.length + fileBytes.length, tail.length);

        HttpClient httpClient = HttpClient.newHttpClient();
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/v1/reports"))
                .header("Origin", "http://localhost:5173")
                .header("Authorization", "Bearer " + jwt)
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(full))
                .build();
        return httpClient.send(req, HttpResponse.BodyHandlers.ofString());
    }
}
