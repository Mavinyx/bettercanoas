package br.gov.rs.canoas.bettercanoas.domain.user;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Role {
    ADMIN("ROLE_ADMIN"),
    PLAYER("ROLE_PLAYER");

    private final String authority;
}
