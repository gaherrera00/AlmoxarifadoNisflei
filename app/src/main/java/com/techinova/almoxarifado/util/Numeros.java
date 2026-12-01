package com.techinova.almoxarifado.util;

import java.util.regex.Pattern;

/** Conversão segura de texto digitado para número. Nunca lança exceção. */
public final class Numeros {

    private static final Pattern INTEIRO = Pattern.compile("^\\d{1,9}$");

    private Numeros() {
    }

    /** Inteiro maior que zero, ou null se o texto for vazio, inválido ou grande demais. */
    public static Long inteiroPositivo(String texto) {
        return converter(texto, 1);
    }

    /** Inteiro maior ou igual a zero, ou null se inválido. */
    public static Long inteiroNaoNegativo(String texto) {
        return converter(texto, 0);
    }

    private static Long converter(String texto, long minimo) {
        if (texto == null) {
            return null;
        }
        String limpo = texto.trim();
        if (!INTEIRO.matcher(limpo).matches()) {
            return null;
        }
        long valor = Long.parseLong(limpo);
        return valor >= minimo ? valor : null;
    }
}
