package com.techinova.almoxarifado.util;

import java.util.regex.Pattern;

/** Validações do cadastro de itens. */
public final class ValidacaoItem {

    // O código vira id de documento no Firestore: sem barra, e não pode ser "." ou "..".
    private static final Pattern CODIGO = Pattern.compile("^[A-Za-z0-9_-][A-Za-z0-9._-]{2,47}$");

    private ValidacaoItem() {
    }

    public static boolean codigoValido(String codigo) {
        return codigo != null && CODIGO.matcher(codigo.trim()).matches();
    }

    public static boolean textoValido(String texto, int tamanhoMaximo) {
        if (texto == null) {
            return false;
        }
        int tamanho = texto.trim().length();
        return tamanho > 0 && tamanho <= tamanhoMaximo;
    }
}
