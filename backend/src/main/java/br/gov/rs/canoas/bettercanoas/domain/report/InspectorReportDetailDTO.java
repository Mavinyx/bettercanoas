package br.gov.rs.canoas.bettercanoas.domain.report;

import br.gov.rs.canoas.bettercanoas.domain.inimigo.InimigoDTO;
import br.gov.rs.canoas.bettercanoas.domain.status.StatusDenuncia;

import java.time.LocalDateTime;

public record InspectorReportDetailDTO(
        Integer id,
        String imagemUrl,
        String endereco,
        Double latitude,
        Double longitude,
        CategoriaLixo categoria,
        Integer severidade,
        String justificativaIa,
        StatusDenuncia status,
        LocalDateTime criadoEm,
        InspectorReportUserDTO usuario,
        Integer dano,
        InimigoDTO inimigo
) {
    public static InspectorReportDetailDTO fromEntity(DenunciaLixo denuncia) {
        String imagemUrl = denuncia.getCaminhoImagem() != null && !denuncia.getCaminhoImagem().isBlank()
                ? "/api/v1/inspector/reports/" + denuncia.getId() + "/image"
                : null;
        return new InspectorReportDetailDTO(
                denuncia.getId(),
                imagemUrl,
                denuncia.getEndereco(),
                denuncia.getCoordenadas().getY(),
                denuncia.getCoordenadas().getX(),
                denuncia.getCategoria(),
                denuncia.getSeveridade(),
                denuncia.getJustificativaIa(),
                denuncia.getStatus(),
                denuncia.getCriadoEm(),
                InspectorReportUserDTO.fromEntity(denuncia.getUsuario()),
                denuncia.getDano(),
                denuncia.getInimigo() != null ? InimigoDTO.fromEntity(denuncia.getInimigo()) : null
        );
    }
}
