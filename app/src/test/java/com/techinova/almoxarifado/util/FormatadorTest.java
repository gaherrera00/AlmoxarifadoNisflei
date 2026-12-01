package com.techinova.almoxarifado.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Date;
import java.util.TimeZone;

public class FormatadorTest {

    @Test
    public void dataHora_formataNoPadraoBrasileiro() {
        // 2026-11-28T17:35:00Z
        Date data = new Date(1795887300000L);
        assertEquals("28/11/2026 14:35", Formatador.dataHora(data, TimeZone.getTimeZone("America/Sao_Paulo")));
    }

    @Test
    public void dataHora_nulaVira_agora() {
        assertEquals("agora", Formatador.dataHora(null));
    }
}
