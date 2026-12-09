package br.gov.rs.canoas.bettercanoas.domain.status;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum StatusDenuncia {
    VALIDATED(1),
    REJECTED_AI(2),
    CLEANED(3);

    private final Integer id;

    public static StatusDenuncia fromId(Integer id) {
        for (StatusDenuncia status : values()) {
            if (status.id.equals(id)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Status de denúncia ID inválido: " + id);
    }
}
