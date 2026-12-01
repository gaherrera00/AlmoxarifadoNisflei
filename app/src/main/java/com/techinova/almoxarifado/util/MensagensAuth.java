package com.techinova.almoxarifado.util;

import android.content.Context;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.techinova.almoxarifado.R;

/** Traduz exceções do Firebase Authentication para mensagens em português. */
public final class MensagensAuth {

    private MensagensAuth() {
    }

    public static String traduzir(Context contexto, Exception e) {
        if (e instanceof FirebaseNetworkException) {
            return contexto.getString(R.string.erro_rede);
        }
        if (e instanceof FirebaseAuthUserCollisionException) {
            return contexto.getString(R.string.erro_email_em_uso);
        }
        // WeakPassword herda de InvalidCredentials: precisa vir antes.
        if (e instanceof FirebaseAuthWeakPasswordException) {
            return contexto.getString(R.string.erro_senha_fraca);
        }
        if (e instanceof FirebaseAuthInvalidUserException
                || e instanceof FirebaseAuthInvalidCredentialsException) {
            return contexto.getString(R.string.erro_credenciais);
        }
        return contexto.getString(R.string.erro_generico);
    }
}
