package br.gov.rs.canoas.bettercanoas.domain.admin;

import java.util.List;

public record AdminInimigosOverviewDTO(
        long total,
        long ativos,
        long derrotados,
        long hpAtualTotal,
        long hpMaxTotal,
        List<AdminBairroCriticoDTO> bairrosCriticos
) {
}
