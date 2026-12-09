package br.gov.rs.canoas.bettercanoas.domain.admin;

import java.util.List;

public record AdminUsuariosOverviewDTO(
        long total,
        long jogadores,
        long inspetores,
        long administradores,
        List<AdminTopUserDTO> topPorXp
) {
}
