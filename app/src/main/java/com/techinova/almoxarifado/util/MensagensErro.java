package com.techinova.almoxarifado.util;

import com.google.firebase.firestore.FirebaseFirestoreException;

/** Mensagens em português para falhas do Firestore. */
public final class MensagensErro {

    public static final String SEM_CONEXAO = "Sem conexão com a internet. Tente novamente.";
    public static final String SEM_PERMISSAO = "Você não tem permissão para esta operação.";
    public static final String GENERICO = "Não foi possível concluir a operação. Tente novamente.";

    private MensagensErro() {
    }

    public static String traduzir(Exception e) {
        if (e instanceof FirebaseFirestoreException) {
            switch (((FirebaseFirestoreException) e).getCode()) {
                case UNAVAILABLE:
                case DEADLINE_EXCEEDED:
                    return SEM_CONEXAO;
                case PERMISSION_DENIED:
                    return SEM_PERMISSAO;
                default:
                    return GENERICO;
            }
        }
        return GENERICO;
    }
}
