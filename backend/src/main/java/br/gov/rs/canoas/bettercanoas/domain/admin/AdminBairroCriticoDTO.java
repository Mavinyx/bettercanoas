package br.gov.rs.canoas.bettercanoas.domain.admin;

import br.gov.rs.canoas.bettercanoas.domain.status.StatusInimigo;

public record AdminBairroCriticoDTO(
        Long bairroId,
        String bairroNome,
        String inimigoNome,
        Integer hpAtual,
        Integer hpMax,
        StatusInimigo status
) {
}
