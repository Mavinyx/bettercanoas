package br.gov.rs.canoas.bettercanoas.domain.admin;

public record AdminOverviewDTO(
        AdminDenunciasOverviewDTO denuncias,
        AdminInimigosOverviewDTO inimigos,
        AdminUsuariosOverviewDTO usuarios
) {
}
