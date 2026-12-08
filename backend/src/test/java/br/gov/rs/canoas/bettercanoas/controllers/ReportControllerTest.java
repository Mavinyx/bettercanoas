package br.gov.rs.canoas.bettercanoas.controllers;

import br.gov.rs.canoas.bettercanoas.domain.ai.AiAnalysisResult;
import br.gov.rs.canoas.bettercanoas.domain.bairro.Bairro;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.Inimigo;
import br.gov.rs.canoas.bettercanoas.domain.report.CategoriaLixo;
import br.gov.rs.canoas.bettercanoas.domain.report.ReportRequestDTO;
import br.gov.rs.canoas.bettercanoas.domain.report.ReportResponseDTO;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusDenuncia;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusInimigo;
import br.gov.rs.canoas.bettercanoas.domain.user.User;
import br.gov.rs.canoas.bettercanoas.infra.exception.CoordenadaForaDeCanoasException;
import br.gov.rs.canoas.bettercanoas.infra.exception.InimigoNotFoundException;
import br.gov.rs.canoas.bettercanoas.services.*;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.ai.content.Media;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class ReportControllerTest {

    private final InimigoService inimigoService = mock(InimigoService.class);
    private final ReportService reportService = mock(ReportService.class);
    private final FileStorageService fileStorageService = mock(FileStorageService.class);
    private final ImageOptimizationService imageOptimizationService = mock(ImageOptimizationService.class);
    private final AiAnalysisService aiAnalysisService = mock(AiAnalysisService.class);
    private final BairroService bairroService = mock(BairroService.class);

    private final ReportController controller = new ReportController(
            inimigoService,
            reportService,
            fileStorageService,
            imageOptimizationService,
            aiAnalysisService,
            bairroService
    );

    private static ReportRequestDTO criarRequisicao(double longitude, double latitude) {
        MockMultipartFile imagem = new MockMultipartFile(
                "imagem", "lixo.jpg", "image/jpeg", new byte[]{1, 2, 3}
        );
        return new ReportRequestDTO("Rua Teste, 100", longitude, latitude, imagem);
    }

    @Test
    void deveFalharSemProcessarImagemOuIaQuandoCoordenadaEstiverForaDeCanoas() {
        when(bairroService.findByPonto(any())).thenReturn(Optional.empty());

        ReportRequestDTO request = criarRequisicao(-50.0, -30.0);
        User usuario = new User("tester", "hash", "Tester", Set.of());

        CoordenadaForaDeCanoasException ex = assertThrows(
                CoordenadaForaDeCanoasException.class,
                () -> controller.report(request, usuario)
        );

        assertTrue(ex.getMessage().contains("fora dos limites municipais de Canoas"));
        verify(bairroService).findByPonto(argThat(ponto ->
                ponto.getSRID() == 4326 &&
                ponto.getX() == -50.0 &&
                ponto.getY() == -30.0
        ));
        verifyNoInteractions(
                inimigoService,
                imageOptimizationService,
                aiAnalysisService,
                fileStorageService,
                reportService
        );
    }

    @Test
    void deveFalharSemProcessarImagemOuIaQuandoBairroNaoPossuirInimigo() {
        Bairro bairro = new Bairro();
        bairro.setId(7L);
        bairro.setNome("Centro");

        when(bairroService.findByPonto(any())).thenReturn(Optional.of(bairro));
        when(inimigoService.findByBairroId(7L)).thenReturn(Optional.empty());

        ReportRequestDTO request = criarRequisicao(-51.18, -29.91);
        User usuario = new User("tester", "hash", "Tester", Set.of());

        InimigoNotFoundException ex = assertThrows(
                InimigoNotFoundException.class,
                () -> controller.report(request, usuario)
        );

        assertTrue(ex.getMessage().contains("7"));
        verify(bairroService).findByPonto(any());
        verify(inimigoService).findByBairroId(7L);
        verifyNoInteractions(
                imageOptimizationService,
                aiAnalysisService,
                fileStorageService,
                reportService
        );
    }

    @Test
    void deveProcessarImagemIaEArmazenamentoEmOrdemQuandoLocalizacaoForValida() {
        Bairro bairro = new Bairro();
        bairro.setId(1L);
        bairro.setNome("Centro");

        Inimigo inimigo = new Inimigo("Monstro do Entulho", 500, 400, StatusInimigo.ATIVO, bairro);
        inimigo.setId(10);

        Path tempPath = Path.of("tmp-lixo.jpg");
        ImageOptimizationService.OptimizedImage optimizedImage =
                new ImageOptimizationService.OptimizedImage(tempPath, "lixo.jpg");
        Media media = mock(Media.class);
        AiAnalysisResult analysis = new AiAnalysisResult(
                true, CategoriaLixo.ENTULHO, 3, "Entulho acumulado na calçada"
        );

        when(bairroService.findByPonto(any())).thenReturn(Optional.of(bairro));
        when(inimigoService.findByBairroId(1L)).thenReturn(Optional.of(inimigo));
        when(imageOptimizationService.optimize(any())).thenReturn(optimizedImage);
        when(aiAnalysisService.getMedia(tempPath)).thenReturn(media);
        when(aiAnalysisService.analisarImagem(media)).thenReturn(analysis);
        when(fileStorageService.storeImage(tempPath, "lixo.jpg")).thenReturn("reports/lixo.jpg");
        when(reportService.salvarDenuncia(
                any(), eq("Rua Teste, 100"), any(), eq(StatusDenuncia.VALIDATED),
                any(), eq(CategoriaLixo.ENTULHO), eq(3), eq("Entulho acumulado na calçada"),
                eq("reports/lixo.jpg"), eq(inimigo)
        )).thenReturn(120);

        ReportRequestDTO request = criarRequisicao(-51.1836, -29.9177);
        User usuario = new User("tester", "hash", "Tester", Set.of());

        ResponseEntity<ReportResponseDTO> response = controller.report(request, usuario);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().valido());
        assertEquals(120, response.getBody().dano());
        assertEquals(CategoriaLixo.ENTULHO, response.getBody().categoria());
        assertEquals(10, response.getBody().inimigo().id());

        InOrder inOrder = inOrder(
                bairroService,
                inimigoService,
                imageOptimizationService,
                aiAnalysisService,
                fileStorageService,
                reportService
        );
        inOrder.verify(bairroService).findByPonto(any());
        inOrder.verify(inimigoService).findByBairroId(1L);
        inOrder.verify(imageOptimizationService).optimize(request.imagem());
        inOrder.verify(aiAnalysisService).getMedia(tempPath);
        inOrder.verify(aiAnalysisService).analisarImagem(media);
        inOrder.verify(fileStorageService).storeImage(tempPath, "lixo.jpg");
        inOrder.verify(reportService).salvarDenuncia(
                any(), eq("Rua Teste, 100"), eq(usuario), eq(StatusDenuncia.VALIDATED),
                any(), eq(CategoriaLixo.ENTULHO), eq(3), eq("Entulho acumulado na calçada"),
                eq("reports/lixo.jpg"), eq(inimigo)
        );
        inOrder.verify(imageOptimizationService).delete(optimizedImage);
    }
}
