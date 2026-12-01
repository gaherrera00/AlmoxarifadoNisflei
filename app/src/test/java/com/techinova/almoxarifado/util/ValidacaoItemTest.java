package com.techinova.almoxarifado.util;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ValidacaoItemTest {

    @Test
    public void codigoValido_aceitaCodigosDeBarrasEInternos() {
        assertTrue(ValidacaoItem.codigoValido("7891000100103"));
        assertTrue(ValidacaoItem.codigoValido("PAR-M8-30"));
        assertTrue(ValidacaoItem.codigoValido(" LUVA_G.01 "));
    }

    @Test
    public void codigoValido_recusaCaracteresQueQuebramIdDeDocumento() {
        assertFalse(ValidacaoItem.codigoValido(null));
        assertFalse(ValidacaoItem.codigoValido(""));
        assertFalse(ValidacaoItem.codigoValido("12"));
        assertFalse(ValidacaoItem.codigoValido("abc/def"));
        assertFalse(ValidacaoItem.codigoValido("abc def"));
        assertFalse(ValidacaoItem.codigoValido(".."));
        assertFalse(ValidacaoItem.codigoValido("...."));
    }

    @Test
    public void textoValido_respeitaTamanhoMaximo() {
        assertTrue(ValidacaoItem.textoValido("Parafuso sextavado M8", 80));
        assertFalse(ValidacaoItem.textoValido("   ", 80));
        assertFalse(ValidacaoItem.textoValido(null, 80));
        assertFalse(ValidacaoItem.textoValido("1234567", 6));
    }
}
