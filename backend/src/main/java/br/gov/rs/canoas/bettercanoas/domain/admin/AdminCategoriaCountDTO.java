package br.gov.rs.canoas.bettercanoas.domain.admin;

import br.gov.rs.canoas.bettercanoas.domain.report.CategoriaLixo;

public record AdminCategoriaCountDTO(
        CategoriaLixo categoria,
        long total
) {
}
