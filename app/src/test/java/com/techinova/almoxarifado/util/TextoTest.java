package com.techinova.almoxarifado.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class TextoTest {

    @Test
    public void normalizar_ignoraAcentoECaixa() {
        assertEquals("rolamento de acao", Texto.normalizar("  Rolamento de Ação "));
        assertEquals("", Texto.normalizar(null));
    }
}
