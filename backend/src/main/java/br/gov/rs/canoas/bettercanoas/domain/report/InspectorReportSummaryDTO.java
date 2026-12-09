package br.gov.rs.canoas.bettercanoas.domain.report;

import br.gov.rs.canoas.bettercanoas.domain.status.StatusDenuncia;

import java.time.LocalDateTime;

public record InspectorReportSummaryDTO(
        Integer id,
        StatusDenuncia status,
        LocalDateTime criadoEm,
        String endereco,
        CategoriaLixo categoria,
        Integer severidade,
        Integer dano,
        Double latitude,
        Double longitude
) {
    public static InspectorReportSummaryDTO fromEntity(DenunciaLixo denuncia) {
        return new InspectorReportSummaryDTO(
                denuncia.getId(),
                denuncia.getStatus(),
                denuncia.getCriadoEm(),
                denuncia.getEndereco(),
                denuncia.getCategoria(),
                denuncia.getSeveridade(),
                denuncia.getDano(),
                denuncia.getCoordenadas().getY(),
                denuncia.getCoordenadas().getX()
        );
    }
}
