package br.gov.rs.canoas.bettercanoas.domain.bairro;

/**
 * Resumo público de um {@link Bairro} para composição em outros DTOs.
 */
public record BairroResumoDTO(String slug, String nome) {
    public static BairroResumoDTO fromEntity(Bairro bairro) {
        return new BairroResumoDTO(bairro.getSlug(), bairro.getNome());
    }
}
