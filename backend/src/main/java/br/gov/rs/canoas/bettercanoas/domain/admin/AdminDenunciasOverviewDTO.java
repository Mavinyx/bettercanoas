package br.gov.rs.canoas.bettercanoas.domain.admin;

import java.util.List;

public record AdminDenunciasOverviewDTO(
        long total,
        long validadas,
        long limpas,
        long rejeitadasIa,
        double taxaLimpeza,
        List<AdminCategoriaCountDTO> porCategoria,
        List<AdminBairroDenunciasDTO> topBairrosPendentes
) {
}
