package br.gov.rs.canoas.bettercanoas.infra.exception;

import br.gov.rs.canoas.bettercanoas.domain.user.Papel;
import br.gov.rs.canoas.bettercanoas.domain.user.Role;
import br.gov.rs.canoas.bettercanoas.domain.user.User;
import br.gov.rs.canoas.bettercanoas.domain.user.UserRepository;
import br.gov.rs.canoas.bettercanoas.infra.security.SecurityConfigurations;
import br.gov.rs.canoas.bettercanoas.infra.security.SecurityFilter;
import br.gov.rs.canoas.bettercanoas.infra.security.TokenService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@SpringBootTest(
        classes = GlobalExceptionHandlerTest.TestApp.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "cors.allowed-origins=http://localhost:5173",
                "api.security.token.secret=test-secret",
                "spring.ai.google.genai.api-key=dummy"
        }
)
class GlobalExceptionHandlerTest {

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
            TestErrorController.class
    })
    static class TestApp {}

    record SampleJsonRequest(
            @NotBlank(message = "O nome é obrigatório") String nome,
            @NotNull(message = "A quantidade é obrigatória") Integer quantidade
    ) {}

    record SampleFormRequest(
            @NotBlank(message = "O endereço é obrigatório") String endereco
    ) {}

    @RestController
    @RequestMapping("/api/v1/test-errors")
    static class TestErrorController {

        @PostMapping("/validation-json")
        public String validateJson(@RequestBody @Valid SampleJsonRequest body) {
            return "ok";
        }

        @PostMapping("/validation-form")
        public String validateForm(@ModelAttribute @Valid SampleFormRequest form) {
            return "ok";
        }

        @GetMapping("/out-of-bounds")
        public String outOfBounds() {
            throw new CoordenadaForaDeCanoasException();
        }

        @GetMapping("/storage-failure")
        public String storageFailure() {
            throw new ImageStorageException("Failed at /var/lib/uploads/secret.jpg", new java.io.IOException("disk full"));
        }

        @GetMapping("/db-conflict")
        public String dbConflict() {
            throw new org.springframework.dao.DataIntegrityViolationException(
                    "could not execute statement [ERROR: duplicate key value violates unique constraint \"uk_login\"] [insert into usuario ...]");
        }

        @GetMapping("/db-failure")
        public String dbFailure() {
            throw new org.springframework.dao.DataAccessResourceFailureException(
                    "Unable to acquire JDBC Connection; SQL [select * from denuncia_lixo]");
        }

        @PostMapping("/multipart")
        public String multipart(@RequestPart("imagem") org.springframework.web.multipart.MultipartFile imagem) {
            return "ok";
        }

        @GetMapping("/type-mismatch/{id}")
        public String typeMismatch(@PathVariable Long id) {
            return "ok";
        }

        @GetMapping("/unexpected")
        public String unexpected() {
            throw new NullPointerException("Internal secret state at com.example.Foo:42");
        }

        @GetMapping("/bairro-not-found")
        public String bairroNotFound() {
            throw new BairroNotFoundException(99L);
        }

        @GetMapping("/illegal-arg")
        public String illegalArg() {
            throw new IllegalArgumentException("Parâmetro de negócio inválido");
        }

        @GetMapping("/auth-error")
        public String authError() {
            throw new org.springframework.security.authentication.BadCredentialsException("bad");
        }

        @GetMapping("/access-denied")
        public String accessDenied() {
            throw new org.springframework.security.access.AccessDeniedException("denied");
        }
    }

    @LocalServerPort
    int port;

    @MockitoBean
    UserRepository userRepository;

    @Autowired
    TokenService tokenService;

    @Autowired
    ObjectMapper objectMapper;

    private String jwt;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @BeforeEach
    void setUp() {
        User user = new User("tester", "hash", "Tester", Set.of(new Papel(Role.PLAYER.getAuthority())));
        when(userRepository.findByLogin("tester")).thenReturn(user);
        jwt = tokenService.generateToken(user);
    }

    @Test
    void shouldReturn400WithApiErrorDtoWhenJsonValidationFails() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/v1/test-errors/validation-json"))
                .header("Authorization", "Bearer " + jwt)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"nome\":\"\"}"))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.statusCode());
        JsonNode json = objectMapper.readTree(response.body());
        assertNotNull(json.get("timestamp"));
        assertEquals(400, json.get("status").asInt());
        assertEquals("Dados inválidos", json.get("erro").asText());
        String mensagem = json.get("mensagem").asText();
        assertTrue(mensagem.contains("O nome é obrigatório"), "Expected nome error in: " + mensagem);
        assertTrue(mensagem.contains("A quantidade é obrigatória"), "Expected quantidade error in: " + mensagem);
    }

    @Test
    void shouldReturn400WithApiErrorDtoWhenModelAttributeValidationFails() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/v1/test-errors/validation-form"))
                .header("Authorization", "Bearer " + jwt)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("endereco="))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.statusCode());
        JsonNode json = objectMapper.readTree(response.body());
        assertNotNull(json.get("timestamp"));
        assertEquals(400, json.get("status").asInt());
        assertEquals("Dados inválidos", json.get("erro").asText());
        assertTrue(json.get("mensagem").asText().contains("O endereço é obrigatório"));
    }

    @Test
    void shouldReturn422WithApiErrorDtoWhenCoordinatesAreOutsideCanoas() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/v1/test-errors/out-of-bounds"))
                .header("Authorization", "Bearer " + jwt)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(422, response.statusCode());
        JsonNode json = objectMapper.readTree(response.body());
        assertNotNull(json.get("timestamp"));
        assertEquals(422, json.get("status").asInt());
        assertEquals("Coordenada fora de Canoas", json.get("erro").asText());
        assertFalse(json.get("mensagem").asText().isBlank());
    }

    @Test
    void shouldReturn500WithSafeMessageWhenStorageFails() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/v1/test-errors/storage-failure"))
                .header("Authorization", "Bearer " + jwt)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(500, response.statusCode());
        JsonNode json = objectMapper.readTree(response.body());
        assertNotNull(json.get("timestamp"));
        assertEquals(500, json.get("status").asInt());
        assertEquals("Erro ao armazenar imagem", json.get("erro").asText());
        String mensagem = json.get("mensagem").asText();
        assertFalse(mensagem.contains("/var/lib/uploads"));
        assertFalse(mensagem.contains("disk full"));
    }

    @Test
    void shouldReturn409WithSafeMessageOnDataIntegrityViolation() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/v1/test-errors/db-conflict"))
                .header("Authorization", "Bearer " + jwt)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(409, response.statusCode());
        JsonNode json = objectMapper.readTree(response.body());
        assertNotNull(json.get("timestamp"));
        assertEquals(409, json.get("status").asInt());
        assertEquals("Conflito de dados", json.get("erro").asText());
        String mensagem = json.get("mensagem").asText();
        assertFalse(mensagem.contains("insert into"));
        assertFalse(mensagem.contains("uk_login"));
    }

    @Test
    void shouldReturn500WithSafeMessageOnDataAccessFailure() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/v1/test-errors/db-failure"))
                .header("Authorization", "Bearer " + jwt)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(500, response.statusCode());
        JsonNode json = objectMapper.readTree(response.body());
        assertNotNull(json.get("timestamp"));
        assertEquals(500, json.get("status").asInt());
        assertEquals("Erro de persistência", json.get("erro").asText());
        String mensagem = json.get("mensagem").asText();
        assertFalse(mensagem.contains("JDBC"));
        assertFalse(mensagem.contains("select *"));
    }

    @Test
    void shouldReturn400WithApiErrorDtoOnMalformedJson() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/v1/test-errors/validation-json"))
                .header("Authorization", "Bearer " + jwt)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{invalid-json"))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(400, response.statusCode());
        JsonNode json = objectMapper.readTree(response.body());
        assertNotNull(json.get("timestamp"));
        assertEquals(400, json.get("status").asInt());
        assertEquals("Requisição inválida", json.get("erro").asText());
        assertFalse(json.get("mensagem").asText().contains("JsonParseException"));
    }

    @Test
    void shouldReturn400WithApiErrorDtoOnMissingMultipartPart() throws Exception {
        String boundary = "----TestBoundary";
        String body = "--" + boundary + "\r\n" +
                "Content-Disposition: form-data; name=\"outro\"\r\n\r\nvalor\r\n" +
                "--" + boundary + "--\r\n";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/v1/test-errors/multipart"))
                .header("Authorization", "Bearer " + jwt)
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(400, response.statusCode());
        JsonNode json = objectMapper.readTree(response.body());
        assertNotNull(json.get("timestamp"));
        assertEquals(400, json.get("status").asInt());
        assertEquals("Requisição inválida", json.get("erro").asText());
    }

    @Test
    void shouldReturn400WithApiErrorDtoOnTypeMismatch() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/v1/test-errors/type-mismatch/abc"))
                .header("Authorization", "Bearer " + jwt)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(400, response.statusCode());
        JsonNode json = objectMapper.readTree(response.body());
        assertNotNull(json.get("timestamp"));
        assertEquals(400, json.get("status").asInt());
        assertEquals("Requisição inválida", json.get("erro").asText());
    }

    @Test
    void shouldReturn500WithSafeMessageOnUnexpectedException() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/v1/test-errors/unexpected"))
                .header("Authorization", "Bearer " + jwt)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(500, response.statusCode());
        JsonNode json = objectMapper.readTree(response.body());
        assertNotNull(json.get("timestamp"));
        assertEquals(500, json.get("status").asInt());
        assertEquals("Erro interno do servidor", json.get("erro").asText());
        String mensagem = json.get("mensagem").asText();
        assertFalse(mensagem.contains("NullPointerException"));
        assertFalse(mensagem.contains("Internal secret state"));
    }

    @Test
    void shouldReturn404WithApiErrorDtoOnBairroNotFound() throws Exception {
        JsonNode json = getAndAssertApiError("/bairro-not-found", 404, "Bairro não encontrado");
        assertTrue(json.get("mensagem").asText().contains("99"));
    }

    @Test
    void shouldReturn400WithApiErrorDtoOnIllegalArgument() throws Exception {
        JsonNode json = getAndAssertApiError("/illegal-arg", 400, "Requisição inválida");
        assertEquals("Parâmetro de negócio inválido", json.get("mensagem").asText());
    }

    @Test
    void shouldReturn401WithApiErrorDtoOnAuthenticationException() throws Exception {
        getAndAssertApiError("/auth-error", 401, "Não autorizado");
    }

    @Test
    void shouldReturn403WithApiErrorDtoOnAccessDeniedException() throws Exception {
        getAndAssertApiError("/access-denied", 403, "Acesso negado");
    }

    @Test
    void shouldReturn405WithApiErrorDtoOnMethodNotSupported() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/v1/test-errors/unexpected"))
                .header("Authorization", "Bearer " + jwt)
                .DELETE()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(405, response.statusCode());
        JsonNode json = objectMapper.readTree(response.body());
        assertNotNull(json.get("timestamp"));
        assertEquals(405, json.get("status").asInt());
        assertEquals("Método não permitido", json.get("erro").asText());
    }

    private JsonNode getAndAssertApiError(String path, int expectedStatus, String expectedErro) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/v1/test-errors" + path))
                .header("Authorization", "Bearer " + jwt)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(expectedStatus, response.statusCode());
        JsonNode json = objectMapper.readTree(response.body());
        assertNotNull(json.get("timestamp"));
        assertEquals(expectedStatus, json.get("status").asInt());
        assertEquals(expectedErro, json.get("erro").asText());
        assertFalse(json.get("mensagem").asText().isBlank());
        return json;
    }
}
