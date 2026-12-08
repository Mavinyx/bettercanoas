package br.gov.rs.canoas.bettercanoas.controllers;

import br.gov.rs.canoas.bettercanoas.domain.ai.AiAnalysisResult;
import br.gov.rs.canoas.bettercanoas.domain.bairro.Bairro;
import br.gov.rs.canoas.bettercanoas.domain.bairro.BairroReportDTO;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.Inimigo;
import br.gov.rs.canoas.bettercanoas.domain.inimigo.InimigoDTO;
import br.gov.rs.canoas.bettercanoas.domain.report.ReportRequestDTO;
import br.gov.rs.canoas.bettercanoas.domain.report.ReportResponseDTO;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusDenuncia;
import br.gov.rs.canoas.bettercanoas.domain.user.User;
import br.gov.rs.canoas.bettercanoas.infra.exception.CoordenadaForaDeCanoasException;
import br.gov.rs.canoas.bettercanoas.infra.exception.InimigoNotFoundException;
import br.gov.rs.canoas.bettercanoas.services.*;
import jakarta.validation.Valid;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.ai.content.Media;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {
    private final InimigoService inimigoService;
    private final ReportService reportService;
    private final FileStorageService fileStorageService;
    private final ImageOptimizationService imageOptimizationService;
    private final AiAnalysisService aiAnalysisService;

    //4326 é o código padrão pra usar o gps
    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
    private final BairroService bairroService;

    public ReportController(InimigoService inimigoService, ReportService reportService, FileStorageService fileStorageService, ImageOptimizationService imageOptimizationService, AiAnalysisService aiAnalysisService, BairroService bairroService) {
        this.inimigoService = inimigoService;
        this.reportService = reportService;
        this.fileStorageService = fileStorageService;
        this.imageOptimizationService = imageOptimizationService;
        this.aiAnalysisService = aiAnalysisService;
        this.bairroService = bairroService;
    }

    @PostMapping
    public ResponseEntity<ReportResponseDTO> report(
            @ModelAttribute @Valid ReportRequestDTO data,
            @AuthenticationPrincipal User usuarioLogado
    ) {
        Point coordernadas = geometryFactory.createPoint(new Coordinate(data.longitude(), data.latitude()));

        Bairro bairro = bairroService.findByPonto(coordernadas)
                .orElseThrow(() -> new CoordenadaForaDeCanoasException(data.latitude(), data.longitude()));

        Inimigo inimigo = inimigoService.findByBairroId(bairro.getId())
                .orElseThrow(() -> InimigoNotFoundException.forBairro(bairro.getId()));

        ImageOptimizationService.OptimizedImage imagemOtimizada =
                imageOptimizationService.optimize(data.imagem());
        AiAnalysisResult analysis;
        try {
            Media media = aiAnalysisService.getMedia(imagemOtimizada.path());
            analysis = aiAnalysisService.analisarImagem(media);

            StatusDenuncia status = StatusDenuncia.VALIDATED;

            if (!analysis.valido()) {
                status = StatusDenuncia.REJECTED_AI;
                this.reportService.salvarDenuncia(
                        LocalDateTime.now(), data.endereco(), usuarioLogado,
                        status, coordernadas,
                        analysis.categoria(), analysis.severidade(), analysis.justificativa(),
                        null, null
                );
                return ResponseEntity.badRequest().body(
                        new ReportResponseDTO(
                                analysis.justificativa(),
                                analysis.severidade(),
                                false,
                                status,
                                analysis.categoria(),
                                0,
                                data.latitude(),
                                data.longitude(),
                                null
                        )
                );
            }

            String caminho = fileStorageService.storeImage(
                    imagemOtimizada.path(), imagemOtimizada.originalFilename());

            Integer dano = this.reportService.salvarDenuncia(
                    LocalDateTime.now(), data.endereco(), usuarioLogado, status,
                    coordernadas, analysis.categoria(), analysis.severidade(),
                    analysis.justificativa(), caminho, inimigo);

            return ResponseEntity.ok(new ReportResponseDTO(
                    analysis.justificativa(), analysis.severidade(), true, status,
                    analysis.categoria(), dano, data.latitude(), data.longitude(),
                    InimigoDTO.fromEntity(inimigo)));
        } finally {
            imageOptimizationService.delete(imagemOtimizada);
        }
    }

    @GetMapping("/mine")
    public ResponseEntity<List<ReportResponseDTO>> mineReports(
            @AuthenticationPrincipal User usuarioLogado
    ){
        return ResponseEntity.ok(reportService.getAllReportsByUser(usuarioLogado));
    }

    @GetMapping("/bairros")
    public ResponseEntity<List<BairroReportDTO>> getBairrosForReport() {
        return ResponseEntity.ok(bairroService.findAllForReport());
    }

    @GetMapping("/bairros/{id}")
    public ResponseEntity<BairroReportDTO> getBairroForReportById(@PathVariable Long id) {
        return ResponseEntity.ok(bairroService.findByIdForReport(id));
    }
}