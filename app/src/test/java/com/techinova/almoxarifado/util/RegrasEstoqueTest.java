package com.techinova.almoxarifado.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class RegrasEstoqueTest {

    @Test
    public void entrada_somaAoSaldo() {
        assertEquals(150, RegrasEstoque.entrada(100, 50));
        assertEquals(10, RegrasEstoque.entrada(0, 10));
    }

    @Test
    public void podeReceber_recusaQuantidadeZeroOuNegativa() {
        assertFalse(RegrasEstoque.podeReceber(10, 0));
        assertFalse(RegrasEstoque.podeReceber(10, -5));
    }

    @Test
    public void podeReceber_respeitaSaldoMaximo() {
        assertTrue(RegrasEstoque.podeReceber(RegrasEstoque.SALDO_MAXIMO - 1, 1));
        assertFalse(RegrasEstoque.podeReceber(RegrasEstoque.SALDO_MAXIMO, 1));
    }

    @Test
    public void saida_baixaDoSaldo() {
        assertEquals(70, RegrasEstoque.saida(100, 30));
        assertEquals(0, RegrasEstoque.saida(25, 25));
    }

    @Test
    public void podeBaixar_recusaSaldoNegativo() {
        assertFalse(RegrasEstoque.podeBaixar(10, 11));
        assertFalse(RegrasEstoque.podeBaixar(0, 1));
        assertFalse(RegrasEstoque.podeBaixar(10, 0));
        assertFalse(RegrasEstoque.podeBaixar(10, -2));
        assertTrue(RegrasEstoque.podeBaixar(10, 10));
    }

    @Test(expected = IllegalArgumentException.class)
    public void saida_maiorQueOSaldoLancaExcecao() {
        RegrasEstoque.saida(5, 6);
    }

    @Test(expected = IllegalArgumentException.class)
    public void entrada_comQuantidadeInvalidaLancaExcecao() {
        RegrasEstoque.entrada(10, 0);
    }
}
