package com.techinova.almoxarifado.util;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ValidacaoTest {

    @Test
    public void emailValido_aceitaEmailsComuns() {
        assertTrue(Validacao.emailValido("ana@techinova.com.br"));
        assertTrue(Validacao.emailValido("  joao.silva+estoque@fabrica.com  "));
    }

    @Test
    public void emailValido_recusaInvalidos() {
        assertFalse(Validacao.emailValido(null));
        assertFalse(Validacao.emailValido(""));
        assertFalse(Validacao.emailValido("ana@"));
        assertFalse(Validacao.emailValido("ana@fabrica"));
        assertFalse(Validacao.emailValido("ana fabrica@x.com"));
    }

    @Test
    public void senhaValida_exigeSeisCaracteres() {
        assertFalse(Validacao.senhaValida(null));
        assertFalse(Validacao.senhaValida("12345"));
        assertTrue(Validacao.senhaValida("123456"));
    }

    @Test
    public void nomeValido_exigeTresLetrasSemContarEspacos() {
        assertFalse(Validacao.nomeValido(null));
        assertFalse(Validacao.nomeValido("  Jo "));
        assertTrue(Validacao.nomeValido("Ana"));
    }
}
