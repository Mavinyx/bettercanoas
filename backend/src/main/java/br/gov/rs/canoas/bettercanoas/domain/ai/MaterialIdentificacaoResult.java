package br.gov.rs.canoas.bettercanoas.domain.ai;

import com.fasterxml.jackson.annotation.JsonProperty;

public record MaterialIdentificacaoResult(
        @JsonProperty("identificado")
        boolean identificado,

        @JsonProperty("materialSlug")
        String materialSlug,

        @JsonProperty("categoria")
        String categoria,

        @JsonProperty("justificativa")
        String justificativa
) {
}
