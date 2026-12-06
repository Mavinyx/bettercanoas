package br.gov.rs.canoas.bettercanoas.controllers;

import br.gov.rs.canoas.bettercanoas.domain.ai.AiAnalysisResult;
import br.gov.rs.canoas.bettercanoas.domain.bairro.Bairro;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.Inimigo;
import br.gov.rs.canoas.bettercanoas.domain.report.CategoriaLixo;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusInimigo;
import br.gov.rs.canoas.bettercanoas.domain.user.Papel;
import br.gov.rs.canoas.bettercanoas.domain.user.Role;
import br.gov.rs.canoas.bettercanoas.domain.user.User;
import br.gov.rs.canoas.bettercanoas.domain.user.UserRepository;
import br.gov.rs.canoas.bettercanoas.infra.exception.GlobalExceptionHandler;
import br.gov.rs.canoas.bettercanoas.infra.exception.ImageStorageException;
import br.gov.rs.canoas.bettercanoas.infra.security.SecurityConfigurations;
import br.gov.rs.canoas.bettercanoas.infra.security.SecurityFilter;
import br.gov.rs.canoas.bettercanoas.infra.security.TokenService;
import br.gov.rs.canoas.bettercanoas.services.*;
import org.junit.jupiter.api.BeforeEach;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest(
        classes = ReportControllerErrorTest.TestApp.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "cors.allowed-origins=http://localhost:5173",
                "api.security.token.secret=test-secret",
                "spring.ai.google.genai.api-key=dummy"
        }
)
class ReportControllerErrorTest {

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
    @Autowired ObjectMapper objectMapper;

    private String jwt;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @BeforeEach
    void setUp() {
        User user = new User("tester", "hash", "Tester", Set.of(new Papel(Role.PLAYER.getAuthority())));
        when(userRepository.findByLogin("tester")).thenReturn(user);
        jwt = tokenService.generateToken(user);

        Bairro bairro = new Bairro();
        bairro.setId(1L);
        Inimigo inimigo = new Inimigo("Inimigo Teste", 500, 500, StatusInimigo.ATIVO, bairro);
        when(bairroService.findByPonto(any())).thenReturn(Optional.of(bairro));
        when(inimigoService.findByBairroId(1L)).thenReturn(Optional.of(inimigo));

        when(imageOptimizationService.optimize(any()))
                .thenReturn(new ImageOptimizationService.OptimizedImage(null, "lixo.jpg"));
        when(aiAnalysisService.analisarImagem(any()))
                .thenReturn(new AiAnalysisResult(true, CategoriaLixo.ENTULHO, 3, "Entulho visível"));
    }

    @Test
    void shouldReturn422WhenCoordinatesAreOutsideCanoas() throws Exception {
        when(fileStorageService.storeImage(any(), any())).thenReturn("/uploads/1/lixo.jpg");
        when(bairroService.findByPonto(any())).thenReturn(Optional.empty());

        HttpResponse<String> response = sendValidReportMultipart();

        assertEquals(422, response.statusCode());
        JsonNode json = objectMapper.readTree(response.body());
        assertEquals(422, json.get("status").asInt());
        assertEquals("Coordenada fora de Canoas", json.get("erro").asText());
        assertNotNull(json.get("timestamp"));
    }

    @Test
    void shouldReturn404WhenBairroHasNoInimigo() throws Exception {
        when(fileStorageService.storeImage(any(), any())).thenReturn("/uploads/1/lixo.jpg");
        Bairro bairro = new Bairro();
        bairro.setId(42L);
        when(bairroService.findByPonto(any())).thenReturn(Optional.of(bairro));
        when(inimigoService.findByBairroId(42L)).thenReturn(Optional.empty());

        HttpResponse<String> response = sendValidReportMultipart();

        assertEquals(HttpStatus.NOT_FOUND.value(), response.statusCode());
        JsonNode json = objectMapper.readTree(response.body());
        assertEquals(404, json.get("status").asInt());
        assertEquals("Inimigo não encontrado", json.get("erro").asText());
        assertNotNull(json.get("timestamp"));
    }

    @Test
    void shouldReturn500WithoutLeakingPathWhenStorageFails() throws Exception {
        when(fileStorageService.storeImage(any(), any()))
                .thenThrow(new ImageStorageException("Erro em /home/secret/uploads", new RuntimeException("IO")));

        HttpResponse<String> response = sendValidReportMultipart();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), response.statusCode());
        JsonNode json = objectMapper.readTree(response.body());
        assertEquals(500, json.get("status").asInt());
        assertEquals("Erro ao armazenar imagem", json.get("erro").asText());
        assertFalse(json.get("mensagem").asText().contains("/home/secret"));
    }

    @Test
    void shouldReturn503WithApiErrorDtoWhenAiIsUnavailable() throws Exception {
        when(aiAnalysisService.analisarImagem(any()))
                .thenThrow(new AiAnalysisService.AiUnavailableException(new RuntimeException("503")));

        HttpResponse<String> response = sendValidReportMultipart();

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE.value(), response.statusCode());
        JsonNode json = objectMapper.readTree(response.body());
        assertEquals(503, json.get("status").asInt());
        assertEquals("Serviço de IA indisponível", json.get("erro").asText());
        assertNotNull(json.get("timestamp"));
    }

    @Test
    void shouldReturn400WithApiErrorDtoWhenReportPayloadIsInvalid() throws Exception {
        String boundary = "----ReportErrorBoundary";
        byte[] body = ("--" + boundary + "\r\n" +
                "Content-Disposition: form-data; name=\"endereco\"\r\n\r\n\r\n" +
                "--" + boundary + "--\r\n").getBytes();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/v1/reports"))
                .header("Authorization", "Bearer " + jwt)
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.statusCode());
        JsonNode json = objectMapper.readTree(response.body());
        assertEquals(400, json.get("status").asInt());
        assertEquals("Dados inválidos", json.get("erro").asText());
        assertNotNull(json.get("timestamp"));
    }

    private HttpResponse<String> sendValidReportMultipart() throws Exception {
        String boundary = "----ReportErrorBoundary";
        byte[] body = ("--" + boundary + "\r\n" +
                "Content-Disposition: form-data; name=\"endereco\"\r\n\r\nRua Teste, 123\r\n" +
                "--" + boundary + "\r\n" +
                "Content-Disposition: form-data; name=\"latitude\"\r\n\r\n-29.9177\r\n" +
                "--" + boundary + "\r\n" +
                "Content-Disposition: form-data; name=\"longitude\"\r\n\r\n-51.1836\r\n" +
                "--" + boundary + "\r\n" +
                "Content-Disposition: form-data; name=\"imagem\"; filename=\"lixo.jpg\"\r\n" +
                "Content-Type: image/jpeg\r\n\r\nfake-image-bytes\r\n" +
                "--" + boundary + "--\r\n").getBytes();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/v1/reports"))
                .header("Authorization", "Bearer " + jwt)
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                .build();

        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
