package br.gov.rs.canoas.bettercanoas.domain.admin;

import br.gov.rs.canoas.bettercanoas.domain.user.Role;
import jakarta.validation.constraints.NotNull;

public record UpdateUserRoleRequestDTO(
        @NotNull(message = "Papel é obrigatório")
        Role papel
) {
}
