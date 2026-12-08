package br.gov.rs.canoas.bettercanoas.controllers;

import br.gov.rs.canoas.bettercanoas.domain.report.CategoriaLixo;
import br.gov.rs.canoas.bettercanoas.domain.report.InspectorImagePayload;
import br.gov.rs.canoas.bettercanoas.domain.report.InspectorMapItemDTO;
import br.gov.rs.canoas.bettercanoas.domain.report.InspectorReportDetailDTO;
import br.gov.rs.canoas.bettercanoas.domain.report.InspectorReportFilterDTO;
import br.gov.rs.canoas.bettercanoas.domain.report.InspectorReportSummaryDTO;
import br.gov.rs.canoas.bettercanoas.domain.report.UpdateReportStatusRequestDTO;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusDenuncia;
import br.gov.rs.canoas.bettercanoas.services.InspectorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/inspector")
@PreAuthorize("hasAnyRole('INSPECTOR', 'ADMIN')")
@RequiredArgsConstructor
public class InspectorController {

    private final InspectorService inspectorService;

    @GetMapping("/map")
    public ResponseEntity<List<InspectorMapItemDTO>> getMap(
            @RequestParam(required = false) StatusDenuncia status,
            @RequestParam(required = false) Long bairroId,
            @RequestParam(required = false) CategoriaLixo categoria,
            @RequestParam(required = false) Integer severidade,
            @RequestParam(required = false) String dataInicio,
            @RequestParam(required = false) String dataFim
    ) {
        InspectorReportFilterDTO filter = buildFilter(status, bairroId, categoria, severidade, dataInicio, dataFim);
        return ResponseEntity.ok(inspectorService.getMapReports(filter));
    }

    @GetMapping("/reports")
    public ResponseEntity<Page<InspectorReportSummaryDTO>> getReports(
            @RequestParam(required = false) StatusDenuncia status,
            @RequestParam(required = false) Long bairroId,
            @RequestParam(required = false) CategoriaLixo categoria,
            @RequestParam(required = false) Integer severidade,
            @RequestParam(required = false) String dataInicio,
            @RequestParam(required = false) String dataFim,
            @PageableDefault(size = 20, sort = "criadoEm", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        InspectorReportFilterDTO filter = buildFilter(status, bairroId, categoria, severidade, dataInicio, dataFim);
        return ResponseEntity.ok(inspectorService.getReports(filter, pageable));
    }

    @GetMapping("/reports/{id}")
    public ResponseEntity<InspectorReportDetailDTO> getReportDetail(@PathVariable Long id) {
        return ResponseEntity.ok(inspectorService.getReportDetail(id));
    }

    @GetMapping("/reports/{id}/image")
    public ResponseEntity<Resource> getReportImage(@PathVariable Long id) {
        InspectorImagePayload payload = inspectorService.getReportImage(id);
        return ResponseEntity.ok()
                .contentType(payload.mediaType())
                .body(payload.resource());
    }

    @PatchMapping("/reports/{id}/status")
    public ResponseEntity<InspectorReportDetailDTO> updateReportStatus(
            @PathVariable Long id,
            @RequestBody @Valid UpdateReportStatusRequestDTO request
    ) {
        return ResponseEntity.ok(inspectorService.updateStatus(id, request.status()));
    }

    private InspectorReportFilterDTO buildFilter(
            StatusDenuncia status,
            Long bairroId,
            CategoriaLixo categoria,
            Integer severidade,
            String dataInicio,
            String dataFim
    ) {
        return new InspectorReportFilterDTO(
                status,
                bairroId,
                categoria,
                severidade,
                parseDateTime(dataInicio, false),
                parseDateTime(dataFim, true)
        );
    }

    private LocalDateTime parseDateTime(String value, boolean endOfDay) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        try {
            return LocalDateTime.parse(trimmed);
        } catch (DateTimeParseException ignored) {
            try {
                LocalDate date = LocalDate.parse(trimmed);
                return endOfDay ? date.atTime(LocalTime.MAX) : date.atStartOfDay();
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("Formato de data inválido: " + value);
            }
        }
    }
}
