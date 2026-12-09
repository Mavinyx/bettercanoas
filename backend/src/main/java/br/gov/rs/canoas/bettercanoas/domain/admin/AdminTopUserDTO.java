package br.gov.rs.canoas.bettercanoas.domain.admin;

public record AdminTopUserDTO(
        Long id,
        String nome,
        String login,
        Integer xp
) {
}
