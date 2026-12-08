package br.gov.rs.canoas.bettercanoas.domain.material;

import java.util.List;

/**
 * Representação pública de um {@link Material} de descarte com suas palavras-chave associadas.
 */
public record MaterialDTO(
        Integer id,
        String slug,
        String nome,
        String origem,
        String composicao,
        String urlImagem,
        String orientacao,
        String corLixeira,
        String corHex,
        List<String> palavrasChave
) {
    public static MaterialDTO fromEntity(Material material) {
        List<String> palavras = material.getPalavrasChave() == null
                ? List.of()
                : material.getPalavrasChave().stream()
                        .map(PalavraChave::getNome)
                        .toList();

        return new MaterialDTO(
                material.getId(),
                material.getSlug(),
                material.getNome(),
                material.getOrigem(),
                material.getComposicao(),
                material.getUrlImagem(),
                material.getOrientacao(),
                material.getCorLixeira(),
                material.getCorHex(),
                palavras
        );
    }
}
