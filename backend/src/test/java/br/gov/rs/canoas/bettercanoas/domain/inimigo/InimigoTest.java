package br.gov.rs.canoas.bettercanoas.domain.inimigo;

import br.gov.rs.canoas.bettercanoas.domain.status.StatusInimigo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InimigoTest {

    @Test
    void deveReduzirHpEManterAtivoQuandoDanoNaoZeraHp() {
        Inimigo inimigo = new Inimigo("Monstro do Plástico", 200, 200, StatusInimigo.ATIVO, null);

        inimigo.receberDano(80);

        assertEquals(120, inimigo.getHpAtual());
        assertEquals(StatusInimigo.ATIVO, inimigo.getStatus());
    }

    @Test
    void deveZerarHpEDerrotarQuandoDanoForIgualAoHpAtual() {
        Inimigo inimigo = new Inimigo("Monstro do Plástico", 200, 100, StatusInimigo.ATIVO, null);

        inimigo.receberDano(100);

        assertEquals(0, inimigo.getHpAtual());
        assertEquals(StatusInimigo.DERROTADO, inimigo.getStatus());
    }

    @Test
    void deveLimitarHpAZeroEDerrotarQuandoDanoExcederHpAtual() {
        Inimigo inimigo = new Inimigo("Monstro do Plástico", 200, 50, StatusInimigo.ATIVO, null);

        inimigo.receberDano(150);

        assertEquals(0, inimigo.getHpAtual());
        assertEquals(StatusInimigo.DERROTADO, inimigo.getStatus());
    }

    @Test
    void deveRejeitarDanoNuloOuNegativoSemAlterarEstado() {
        Inimigo inimigo = new Inimigo("Monstro do Plástico", 200, 100, StatusInimigo.ATIVO, null);

        assertThrows(IllegalArgumentException.class, () -> inimigo.receberDano(null));
        assertThrows(IllegalArgumentException.class, () -> inimigo.receberDano(-10));
        assertEquals(100, inimigo.getHpAtual());
        assertEquals(StatusInimigo.ATIVO, inimigo.getStatus());
    }

    @Test
    void deveRejeitarCombinacoesInvalidasDeHpEStatusNaCriacao() {
        assertThrows(IllegalArgumentException.class,
                () -> new Inimigo("Inimigo Teste", 0, 0, StatusInimigo.DERROTADO, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Inimigo("Inimigo Teste", -100, 0, StatusInimigo.DERROTADO, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Inimigo("Inimigo Teste", 200, -1, StatusInimigo.ATIVO, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Inimigo("Inimigo Teste", 200, 201, StatusInimigo.ATIVO, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Inimigo("Inimigo Teste", 200, 0, StatusInimigo.ATIVO, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Inimigo("Inimigo Teste", 200, 10, StatusInimigo.DERROTADO, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Inimigo("Inimigo Teste", null, 10, StatusInimigo.ATIVO, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Inimigo("Inimigo Teste", 200, null, StatusInimigo.ATIVO, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Inimigo("Inimigo Teste", 200, 10, null, null));
    }
}
