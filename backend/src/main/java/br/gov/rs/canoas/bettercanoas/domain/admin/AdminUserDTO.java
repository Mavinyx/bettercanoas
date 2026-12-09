package br.gov.rs.canoas.bettercanoas.domain.admin;

import br.gov.rs.canoas.bettercanoas.domain.user.Role;
import br.gov.rs.canoas.bettercanoas.domain.user.User;
import org.springframework.security.core.GrantedAuthority;

import java.util.List;

public record AdminUserDTO(
        Long id,
        String nome,
        String login,
        Integer xp,
        List<String> papeis,
        boolean admin,
        boolean inspetor
) {
    public static AdminUserDTO fromEntity(User user) {
        List<String> authorities = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        boolean isAdmin = authorities.contains(Role.ADMIN.getAuthority());
        boolean isInspetor = authorities.contains(Role.INSPECTOR.getAuthority());
        return new AdminUserDTO(
                user.getId(),
                user.getNome(),
                user.getLogin(),
                user.getXp(),
                authorities,
                isAdmin,
                isInspetor
        );
    }
}
