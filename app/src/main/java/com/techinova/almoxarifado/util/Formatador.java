package com.techinova.almoxarifado.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public final class Formatador {

    private Formatador() {
    }

    /** "28/11/2026 14:35". Data nula (ainda sem horário do servidor) vira "agora". */
    public static String dataHora(Date data) {
        return dataHora(data, TimeZone.getDefault());
    }

    public static String dataHora(Date data, TimeZone fuso) {
        if (data == null) {
            return "agora";
        }
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm", new Locale("pt", "BR"));
        formato.setTimeZone(fuso);
        return formato.format(data);
    }
}
