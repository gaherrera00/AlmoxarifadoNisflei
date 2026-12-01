package com.techinova.almoxarifado.util;

import android.content.Context;
import android.view.View;
import android.view.inputmethod.InputMethodManager;

public final class Teclado {

    private Teclado() {
    }

    /** Esconde o teclado, para o usuário ver a mensagem de resultado depois de enviar um formulário. */
    public static void esconder(View view) {
        InputMethodManager imm = (InputMethodManager) view.getContext()
                .getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}
