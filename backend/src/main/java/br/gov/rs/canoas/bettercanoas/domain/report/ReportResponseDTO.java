package br.gov.rs.canoas.bettercanoas.domain.report;

import br.gov.rs.canoas.bettercanoas.domain.inimigo.InimigoDTO;
import br.gov.rs.canoas.bettercanoas.domain.report.CategoriaLixo;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusDenuncia;

public record ReportResponseDTO (
    String justificativaIa,
    Integer severidade,
    Boolean valido,
    StatusDenuncia status,
    CategoriaLixo categoria,
    Integer dano,
    Double latitude, // y
    Double longitude, // x
    InimigoDTO inimigo
) {
    public static ReportResponseDTO fromEntity(DenunciaLixo denunciaLixo){
        StatusDenuncia status = denunciaLixo.getStatus();
        boolean valido = status == StatusDenuncia.VALIDATED || status == StatusDenuncia.CLEANED;
        return new ReportResponseDTO(
                denunciaLixo.getJustificativaIa(),
                denunciaLixo.getSeveridade(),
                valido,
                status,
                denunciaLixo.getCategoria(),
                denunciaLixo.getDano(),
                denunciaLixo.getCoordenadas().getY(),
                denunciaLixo.getCoordenadas().getX(),
                denunciaLixo.getInimigo() != null ? InimigoDTO.fromEntity(denunciaLixo.getInimigo()) : null
        );
    }
}
