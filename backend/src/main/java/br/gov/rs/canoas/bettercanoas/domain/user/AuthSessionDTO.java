package br.gov.rs.canoas.bettercanoas.domain.user;

public record AuthSessionDTO(
        boolean authenticated,
        UserDTO user
) {
}
