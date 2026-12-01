package com.techinova.almoxarifado.util;

import java.util.regex.Pattern;

/** Validações de formulário sem dependência do Android (testáveis na JVM). */
public final class Validacao {

    public static final int TAMANHO_MINIMO_SENHA = 6;
    public static final int TAMANHO_MINIMO_NOME = 3;

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Validacao() {
    }

    public static boolean emailValido(String email) {
        return email != null && EMAIL.matcher(email.trim()).matches();
    }

    public static boolean senhaValida(String senha) {
        return senha != null && senha.length() >= TAMANHO_MINIMO_SENHA;
    }

    public static boolean nomeValido(String nome) {
        return nome != null && nome.trim().length() >= TAMANHO_MINIMO_NOME;
    }
}
