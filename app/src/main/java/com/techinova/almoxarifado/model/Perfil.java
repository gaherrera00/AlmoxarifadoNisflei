package com.techinova.almoxarifado.model;

import java.util.Locale;

/** Perfis de acesso. O valor fica no campo "perfil" de usuarios/{uid}, definido no console. */
public final class Perfil {

    public static final String ALMOXARIFE = "almoxarife";
    public static final String SOLICITANTE = "solicitante";

    private Perfil() {
    }

    public static String normalizar(String perfil) {
        return perfil == null ? null : perfil.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean valido(String perfil) {
        return ALMOXARIFE.equals(perfil) || SOLICITANTE.equals(perfil);
    }
}
