package br.gov.rs.canoas.bettercanoas.domain.report;

import br.gov.rs.canoas.bettercanoas.domain.user.User;

public record InspectorReportUserDTO(
        Long id,
        String login,
        String nome
) {
    public static InspectorReportUserDTO fromEntity(User user) {
        if (user == null) {
            return null;
        }
        return new InspectorReportUserDTO(
                user.getId(),
                user.getLogin(),
                user.getNome()
        );
    }
}
