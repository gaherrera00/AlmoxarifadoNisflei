package com.techinova.almoxarifado.util;

import android.content.Context;

import androidx.activity.result.ActivityResultCaller;
import androidx.activity.result.ActivityResultLauncher;

import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;
import com.techinova.almoxarifado.R;

/**
 * Leitura de código de barras pela câmera (ZXing). Crie como campo da activity (ou no onCreate),
 * porque o registro do resultado precisa acontecer antes de a tela iniciar.
 */
public class LeitorCodigo {

    public interface Callback {
        void aoLer(String codigo);
    }

    private final ActivityResultLauncher<ScanOptions> launcher;
    private final Context contexto;

    public <A extends Context & ActivityResultCaller> LeitorCodigo(A activity, Callback callback) {
        this.contexto = activity;
        this.launcher = activity.registerForActivityResult(new ScanContract(), resultado -> {
            if (resultado != null && resultado.getContents() != null) {
                callback.aoLer(resultado.getContents().trim());
            }
        });
    }

    public void iniciar() {
        ScanOptions opcoes = new ScanOptions();
        opcoes.setPrompt(contexto.getString(R.string.leitor_instrucao));
        opcoes.setBeepEnabled(true);
        opcoes.setOrientationLocked(false);
        launcher.launch(opcoes);
    }
}
