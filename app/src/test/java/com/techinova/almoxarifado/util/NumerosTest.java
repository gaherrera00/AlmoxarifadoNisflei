package com.techinova.almoxarifado.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class NumerosTest {

    @Test
    public void inteiroPositivo_aceitaNumerosValidos() {
        assertEquals(Long.valueOf(5), Numeros.inteiroPositivo("5"));
        assertEquals(Long.valueOf(120), Numeros.inteiroPositivo("  120 "));
    }

    @Test
    public void inteiroPositivo_recusaZeroVazioETextos() {
        assertNull(Numeros.inteiroPositivo("0"));
        assertNull(Numeros.inteiroPositivo(""));
        assertNull(Numeros.inteiroPositivo(null));
        assertNull(Numeros.inteiroPositivo("abc"));
        assertNull(Numeros.inteiroPositivo("-3"));
        assertNull(Numeros.inteiroPositivo("2,5"));
        assertNull(Numeros.inteiroPositivo("1e3"));
    }

    @Test
    public void inteiroPositivo_recusaNumeroGrandeDemais() {
        assertNull(Numeros.inteiroPositivo("1000000000"));
        assertNull(Numeros.inteiroPositivo("99999999999999999999"));
    }

    @Test
    public void inteiroNaoNegativo_aceitaZero() {
        assertEquals(Long.valueOf(0), Numeros.inteiroNaoNegativo("0"));
        assertNull(Numeros.inteiroNaoNegativo("-1"));
        assertNull(Numeros.inteiroNaoNegativo(" "));
    }
}
