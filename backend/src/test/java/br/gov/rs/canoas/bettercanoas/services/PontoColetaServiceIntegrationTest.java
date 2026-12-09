package br.gov.rs.canoas.bettercanoas.services;

import br.gov.rs.canoas.bettercanoas.domain.pontocoleta.PontoColetaDTO;
import br.gov.rs.canoas.bettercanoas.infra.exception.PontoColetaNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "ai.provider.api-key=test-key")
class PontoColetaServiceIntegrationTest {

    @Autowired
    private PontoColetaService pontoColetaService;

    @Test
    void shouldListAllSeededPontosColetaAndIgnoreBlankFilters() {
        List<PontoColetaDTO> semFiltros = pontoColetaService.findAll(null, null);
        List<PontoColetaDTO> filtrosEmBranco = pontoColetaService.findAll("   ", "");

        assertEquals(17, semFiltros.size());
        assertEquals(17, filtrosEmBranco.size());
    }

    @Test
    void shouldFilterByBairroAndMaterialWithAndSemantics() {
        List<PontoColetaDTO> porBairro = pontoColetaService.findAll("mathias-velho", null);
        assertFalse(porBairro.isEmpty());
        assertTrue(porBairro.size() < 17);
        assertTrue(porBairro.stream().allMatch(p ->
                "mathias-velho".equals(p.bairro().slug()) || p.bairrosProximos().contains("mathias-velho")
        ));

        List<PontoColetaDTO> porMaterial = pontoColetaService.findAll(null, "entulho-obra");
        assertFalse(porMaterial.isEmpty());
        assertTrue(porMaterial.stream().allMatch(p -> p.materiaisAceitos().contains("entulho-obra")));

        List<PontoColetaDTO> combinados = pontoColetaService.findAll("mathias-velho", "entulho-obra");
        assertFalse(combinados.isEmpty());
        assertTrue(combinados.stream().allMatch(p ->
                ("mathias-velho".equals(p.bairro().slug()) || p.bairrosProximos().contains("mathias-velho"))
                        && p.materiaisAceitos().contains("entulho-obra")
        ));

        assertTrue(pontoColetaService.findAll("bairro-inexistente", null).isEmpty());
    }

    @Test
    void shouldFindBySlugOrThrowNotFound() {
        PontoColetaDTO mathias = pontoColetaService.findBySlug("ecoponto-mathias-velho");
        assertEquals("ecoponto-mathias-velho", mathias.slug());
        assertEquals("mathias-velho", mathias.bairro().slug());
        assertNotNull(mathias.contato());
        assertTrue(mathias.latitude() < 0);
        assertTrue(mathias.longitude() < 0);

        assertThrows(PontoColetaNotFoundException.class, () -> pontoColetaService.findBySlug("nao-existe"));
    }
}
