package br.gov.rs.canoas.bettercanoas.domain.admin;

public record AdminBairroDenunciasDTO(
        Long bairroId,
        String bairroNome,
        long pendentes
) {
}
