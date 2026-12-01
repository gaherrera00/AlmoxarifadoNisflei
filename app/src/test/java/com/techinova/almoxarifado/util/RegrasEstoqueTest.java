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

    @Test(expected = IllegalArgumentException.class)
    public void entrada_comQuantidadeInvalidaLancaExcecao() {
        RegrasEstoque.entrada(10, 0);
    }
}
