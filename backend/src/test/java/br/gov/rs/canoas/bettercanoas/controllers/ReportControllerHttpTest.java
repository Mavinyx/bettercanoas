package br.gov.rs.canoas.bettercanoas.controllers;

import br.gov.rs.canoas.bettercanoas.domain.ai.AiAnalysisResult;
import br.gov.rs.canoas.bettercanoas.domain.bairro.Bairro;
import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroReportDTO;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.Inimigo;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.InimigoDTO;
import br.gov.rs.canoas.bettercanoas.domain.regiao.RegiaoDTO;
import br.gov.rs.canoas.bettercanoas.domain.report.CategoriaLixo;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusInimigo;
import br.gov.rs.canoas.bettercanoas.domain.user.Papel;
import br.gov.rs.canoas.bettercanoas.domain.user.Role;
import br.gov.rs.canoas.bettercanoas.domain.user.User;
import br.gov.rs.canoas.bettercanoas.domain.user.UserRepository;
import br.gov.rs.canoas.bettercanoas.infra.exception.BairroNotFoundException;
import br.gov.rs.canoas.bettercanoas.infra.exception.GlobalExceptionHandler;
import br.gov.rs.canoas.bettercanoas.infra.security.SecurityConfigurations;
import br.gov.rs.canoas.bettercanoas.infra.security.SecurityFilter;
import br.gov.rs.canoas.bettercanoas.infra.security.TokenService;
import br.gov.rs.canoas.bettercanoas.services.*;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Point;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.content.Media;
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

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest(
        classes = ReportControllerHttpTest.TestApp.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "api.security.token.secret=test-secret",
                "spring.ai.google.genai.api-key=dummy"
        }
)
class ReportControllerHttpTest {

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
    void deveRejeitarCoordenadaForaDeCanoasSemAcionarIaStorageOuPersistencia() throws Exception {
        User user = new User("tester", "hash", "Tester", Set.of(new Papel(Role.PLAYER.getAuthority())));
        when(userRepository.findByLogin("tester")).thenReturn(user);
        String jwt = tokenService.generateToken(user);

        when(bairroService.findByPonto(any())).thenReturn(Optional.empty());

        HttpResponse<String> response = sendReport(jwt, -30.0346, -51.2177);

        assertEquals(HttpStatus.UNPROCESSABLE_CONTENT.value(), response.statusCode());
        assertTrue(response.body().contains("\"status\":422"));
        assertTrue(response.body().contains("Coordenada fora de Canoas"));

        ArgumentCaptor<Point> pointCaptor = ArgumentCaptor.forClass(Point.class);
        verify(bairroService).findByPonto(pointCaptor.capture());
        Point captured = pointCaptor.getValue();
        assertEquals(4326, captured.getSRID());
        assertEquals(-51.2177, captured.getX(), 1e-6);
        assertEquals(-30.0346, captured.getY(), 1e-6);

        verifyNoInteractions(imageOptimizationService, aiAnalysisService, fileStorageService, reportService, inimigoService);
    }

    @Test
    void deveAceitarCoordenadaDentroDeCanoasECriarDenuncia() throws Exception {
        User user = new User("tester", "hash", "Tester", Set.of(new Papel(Role.PLAYER.getAuthority())));
        when(userRepository.findByLogin("tester")).thenReturn(user);
        String jwt = tokenService.generateToken(user);

        Bairro bairro = new Bairro();
        bairro.setId(1L);
        bairro.setNome("Centro");
        when(bairroService.findByPonto(any())).thenReturn(Optional.of(bairro));

        Path tempPath = Path.of("temp.jpg");
        when(imageOptimizationService.optimize(any()))
                .thenReturn(new ImageOptimizationService.OptimizedImage(tempPath, "lixo.jpg"));
        Media media = mock(Media.class);
        when(aiAnalysisService.getMedia(tempPath)).thenReturn(media);
        when(aiAnalysisService.analisarImagem(media))
                .thenReturn(new AiAnalysisResult(true, CategoriaLixo.ENTULHO, 3, "Entulho em via pública."));
        when(fileStorageService.storeImage(tempPath, "lixo.jpg")).thenReturn("reports/lixo.jpg");

        Inimigo inimigo = new Inimigo("Monstro do Entulho", 1000, 900, StatusInimigo.ATIVO, bairro);
        inimigo.setId(10);
        when(inimigoService.findByBairroId(1L)).thenReturn(Optional.of(inimigo));
        when(reportService.salvarDenuncia(any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(100);

        HttpResponse<String> response = sendReport(jwt, -29.9177, -51.1836);

        assertEquals(HttpStatus.OK.value(), response.statusCode());
        assertTrue(response.body().contains("\"valido\":true"));
        assertTrue(response.body().contains("\"dano\":100"));
        verify(reportService).salvarDenuncia(any(), any(), any(), any(), any(), any(), any(), any(), any(), eq(inimigo));
        verify(imageOptimizationService).delete(any());
    }

    @Test
    void deveExigirJwtNosEndpointsDeBairrosParaDenuncias() throws Exception {
        HttpClient client = HttpClient.newHttpClient();

        HttpResponse<String> listResp = client.send(
                HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:" + port + "/api/v1/reports/bairros"))
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(HttpStatus.UNAUTHORIZED.value(), listResp.statusCode());

        HttpResponse<String> byIdResp = client.send(
                HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:" + port + "/api/v1/reports/bairros/1"))
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(HttpStatus.UNAUTHORIZED.value(), byIdResp.statusCode());
    }

    @Test
    void deveRetornarBairrosEInimigosAutenticadosEmReportsBairros() throws Exception {
        User user = new User("tester", "hash", "Tester", Set.of(new Papel(Role.PLAYER.getAuthority())));
        when(userRepository.findByLogin("tester")).thenReturn(user);
        String jwt = tokenService.generateToken(user);

        BairroReportDTO dto = new BairroReportDTO(
                1L,
                "43046060501",
                "Guajuviras",
                new RegiaoDTO("Nordeste"),
                new InimigoDTO(10, "Monstro do Plástico", StatusInimigo.ATIVO, 1920, 2000, "Guajuviras")
        );
        when(bairroService.findAllForReport()).thenReturn(List.of(dto));
        when(bairroService.findByIdForReport(1L)).thenReturn(dto);
        when(bairroService.findByIdForReport(999L)).thenThrow(new BairroNotFoundException(999L));

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> listResp = client.send(
                HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:" + port + "/api/v1/reports/bairros"))
                        .header("Authorization", "Bearer " + jwt)
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(HttpStatus.OK.value(), listResp.statusCode());
        assertTrue(listResp.body().contains("\"nome\":\"Guajuviras\""));
        assertTrue(listResp.body().contains("\"inimigo\""));
        assertTrue(listResp.body().contains("\"Monstro do Plástico\""));

        HttpResponse<String> byIdResp = client.send(
                HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:" + port + "/api/v1/reports/bairros/1"))
                        .header("Authorization", "Bearer " + jwt)
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(HttpStatus.OK.value(), byIdResp.statusCode());
        assertTrue(byIdResp.body().contains("\"id\":1"));
        assertTrue(byIdResp.body().contains("\"regiao\":{\"nome\":\"Nordeste\"}"));

        HttpResponse<String> notFoundResp = client.send(
                HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:" + port + "/api/v1/reports/bairros/999"))
                        .header("Authorization", "Bearer " + jwt)
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(HttpStatus.NOT_FOUND.value(), notFoundResp.statusCode());
    }

    private HttpResponse<String> sendReport(String jwt, double latitude, double longitude) throws Exception {
        String boundary = "----BetterCanoasBoundary";
        byte[] head = ("--" + boundary + "\r\n" +
                "Content-Disposition: form-data; name=\"endereco\"\r\n\r\nRua Teste, 123\r\n" +
                "--" + boundary + "\r\n" +
                "Content-Disposition: form-data; name=\"latitude\"\r\n\r\n" + latitude + "\r\n" +
                "--" + boundary + "\r\n" +
                "Content-Disposition: form-data; name=\"longitude\"\r\n\r\n" + longitude + "\r\n" +
                "--" + boundary + "\r\n" +
                "Content-Disposition: form-data; name=\"imagem\"; filename=\"lixo.jpg\"\r\n" +
                "Content-Type: image/jpeg\r\n\r\n").getBytes();
        byte[] fileBytes = new byte[]{1, 2, 3};
        byte[] tail = ("\r\n--" + boundary + "--\r\n").getBytes();
        byte[] full = new byte[head.length + fileBytes.length + tail.length];
        System.arraycopy(head, 0, full, 0, head.length);
        System.arraycopy(fileBytes, 0, full, head.length, fileBytes.length);
        System.arraycopy(tail, 0, full, head.length + fileBytes.length, tail.length);

        HttpClient httpClient = HttpClient.newHttpClient();
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/v1/reports"))
                .header("Authorization", "Bearer " + jwt)
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(full))
                .build();
        return httpClient.send(req, HttpResponse.BodyHandlers.ofString());
    }
}
