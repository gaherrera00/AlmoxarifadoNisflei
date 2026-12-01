package com.techinova.almoxarifado.util;

import android.app.Activity;
import android.content.Intent;

import com.techinova.almoxarifado.model.Perfil;
import com.techinova.almoxarifado.ui.MainActivity;

/**
 * Dados do usuário logado, mantidos em memória. A MainActivity preenche ao ler usuarios/{uid}.
 * A segurança de verdade está nas regras do Firestore; aqui só decidimos o que mostrar.
 */
public final class Sessao {

    private static String nome;
    private static String email;
    private static String perfil;

    private Sessao() {
    }

    public static synchronized void atualizar(String nomeUsuario, String emailUsuario, String perfilUsuario) {
        nome = nomeUsuario;
        email = emailUsuario;
        perfil = perfilUsuario;
    }

    public static synchronized void limpar() {
        nome = null;
        email = null;
        perfil = null;
    }

    public static synchronized String getNome() {
        return nome;
    }

    public static synchronized String getEmail() {
        return email;
    }

    public static synchronized String getPerfil() {
        return perfil;
    }

    public static boolean ehAlmoxarife() {
        return Perfil.ALMOXARIFE.equals(getPerfil());
    }

    public static boolean ehSolicitante() {
        return Perfil.SOLICITANTE.equals(getPerfil());
    }

    /**
     * Garante que o perfil atual está entre os permitidos. Se a sessão estiver vazia (por exemplo,
     * o processo foi recriado) ou o perfil não servir, volta para a tela inicial.
     *
     * @return true se pode continuar; false se a activity já foi encerrada
     */
    public static boolean exigirPerfil(Activity activity, String... permitidos) {
        String atual = getPerfil();
        if (atual != null) {
            for (String p : permitidos) {
                if (p.equals(atual)) {
                    return true;
                }
            }
        }
        Intent intent = new Intent(activity, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        activity.startActivity(intent);
        activity.finish();
        return false;
    }
}
