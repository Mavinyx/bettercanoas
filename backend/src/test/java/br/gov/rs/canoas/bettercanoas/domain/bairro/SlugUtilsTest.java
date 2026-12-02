package br.gov.rs.canoas.bettercanoas.domain.bairro;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SlugUtilsTest {

    @Test
    void deveGerarSlugAsciiSemAcentosEPontuacao() {
        assertEquals("nossa-senhora-das-gracas", SlugUtils.toSlug("Nossa Senhora das Graças"));
        assertEquals("ilha-das-garcas", SlugUtils.toSlug("Ilha das Garças"));
        assertEquals("sao-luis", SlugUtils.toSlug("São Luís"));
        assertEquals("estancia-velha", SlugUtils.toSlug("Estância Velha"));
        assertEquals("brigadeira", SlugUtils.toSlug("Brigadeira"));
        assertEquals("centro", SlugUtils.toSlug("Centro"));
    }
}
