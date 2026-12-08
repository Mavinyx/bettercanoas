package br.gov.rs.canoas.bettercanoas.domain.report;

import br.gov.rs.canoas.bettercanoas.domain.status.StatusDenuncia;

public record InspectorMapItemDTO(
        Integer id,
        Double latitude,
        Double longitude,
        StatusDenuncia status,
        CategoriaLixo categoria,
        Integer severidade,
        String bairro
) {
    public static InspectorMapItemDTO fromEntity(DenunciaLixo denuncia, String bairroNome) {
        String bairro = bairroNome;
        if (bairro == null && denuncia.getInimigo() != null && denuncia.getInimigo().getBairro() != null) {
            bairro = denuncia.getInimigo().getBairro().getNome();
        }
        return new InspectorMapItemDTO(
                denuncia.getId(),
                denuncia.getCoordenadas().getY(),
                denuncia.getCoordenadas().getX(),
                denuncia.getStatus(),
                denuncia.getCategoria(),
                denuncia.getSeveridade(),
                bairro
        );
    }
}
