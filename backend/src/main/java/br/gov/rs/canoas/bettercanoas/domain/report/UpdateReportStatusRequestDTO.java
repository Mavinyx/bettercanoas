package br.gov.rs.canoas.bettercanoas.domain.report;

import br.gov.rs.canoas.bettercanoas.domain.status.StatusDenuncia;
import jakarta.validation.constraints.NotNull;

public record UpdateReportStatusRequestDTO(
        @NotNull(message = "Status é obrigatório")
        StatusDenuncia status
) {
}
