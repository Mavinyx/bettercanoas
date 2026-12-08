package br.gov.rs.canoas.bettercanoas.domain.report;

import br.gov.rs.canoas.bettercanoas.domain.status.StatusDenuncia;

import java.time.LocalDateTime;

public record InspectorReportFilterDTO(
        StatusDenuncia status,
        Long bairroId,
        CategoriaLixo categoria,
        Integer severidade,
        LocalDateTime dataInicio,
        LocalDateTime dataFim
) {
}
