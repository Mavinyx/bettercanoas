package br.gov.rs.canoas.bettercanoas.services;

import br.gov.rs.canoas.bettercanoas.domain.material.Material;
import br.gov.rs.canoas.bettercanoas.domain.material.MaterialDTO;
import br.gov.rs.canoas.bettercanoas.domain.material.MaterialRepository;
import br.gov.rs.canoas.bettercanoas.domain.material.MaterialSeeder;
import br.gov.rs.canoas.bettercanoas.infra.exception.MaterialNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.text.Collator;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "ai.provider.api-key=test-key")
@Transactional
class MaterialServiceIntegrationTest {

    @Autowired
    private MaterialService materialService;

    @Autowired
    private MaterialRepository materialRepository;

    @Autowired
    private MaterialSeeder materialSeeder;

    @Test
    void deveListarMateriaisOrdenadosAlfabeticamentePorNomeComImagemEPalavrasChave() {
        List<MaterialDTO> materiais = materialService.findAll();

        assertEquals(20, materiais.size());
        Collator collator = Collator.getInstance(Locale.forLanguageTag("pt-BR"));
        for (int i = 1; i < materiais.size(); i++) {
            assertTrue(
                    collator.compare(materiais.get(i - 1).nome(), materiais.get(i).nome()) <= 0,
                    "Materiais devem estar ordenados alfabeticamente por nome: "
                            + materiais.get(i - 1).nome() + " > " + materiais.get(i).nome()
            );
        }

        assertTrue(materiais.stream().allMatch(m -> m.urlImagem() != null && !m.urlImagem().isBlank()));
        assertTrue(materiais.stream().allMatch(m -> m.palavrasChave() != null && !m.palavrasChave().isEmpty()));
    }

    @Test
    void deveBuscarMaterialPorSlugOuLancarExcecaoQuandoInexistente() {
        MaterialDTO plastico = materialService.findBySlug("plastico");

        assertEquals("plastico", plastico.slug());
        assertEquals("Plásticos e Isopor", plastico.nome());
        assertEquals("Vermelho", plastico.corLixeira());
        assertEquals("#F44336", plastico.corHex());
        assertNotNull(plastico.urlImagem());
        assertTrue(plastico.palavrasChave().contains("garrafa pet"));

        assertThrows(MaterialNotFoundException.class, () -> materialService.findBySlug("inexistente"));
    }

    @Test
    void deveAtualizarUrlImagemEmMaterialExistenteAoExecutarSeeder() throws Exception {
        Material vidro = materialRepository.findBySlug("vidro").orElseThrow();
        String urlEsperada = vidro.getUrlImagem();
        assertNotNull(urlEsperada);

        vidro.setUrlImagem(null);
        materialRepository.saveAndFlush(vidro);

        materialSeeder.run();

        Material atualizado = materialRepository.findBySlug("vidro").orElseThrow();
        assertEquals(urlEsperada, atualizado.getUrlImagem());
        assertEquals(20, materialRepository.count());
    }
}
