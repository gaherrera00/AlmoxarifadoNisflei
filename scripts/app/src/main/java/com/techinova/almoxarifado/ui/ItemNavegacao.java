package com.techinova.almoxarifado.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.techinova.almoxarifado.R;
import com.techinova.almoxarifado.data.ItemRepository;
import com.techinova.almoxarifado.data.Retorno;
import com.techinova.almoxarifado.model.Item;
import com.techinova.almoxarifado.util.Sessao;
import com.techinova.almoxarifado.util.ValidacaoItem;

/** Regras de navegação a partir de um código de barras lido. */
public final class ItemNavegacao {

    private ItemNavegacao() {
    }

    public static void abrirFicha(Context contexto, String codigo) {
        Intent intent = new Intent(contexto, ItemDetalheActivity.class);
        intent.putExtra(ItemDetalheActivity.EXTRA_CODIGO, codigo);
        contexto.startActivity(intent);
    }

    /** Lê o item pelo código: abre a ficha, oferece cadastro (almoxarife) ou avisa (solicitante). */
    public static void abrirPorCodigo(Activity activity, String codigoLido) {
        String codigo = codigoLido == null ? "" : codigoLido.trim();
        if (!ValidacaoItem.codigoValido(codigo)) {
            Toast.makeText(activity, R.string.erro_codigo_lido, Toast.LENGTH_LONG).show();
            return;
        }
        ItemRepository.buscar(codigo, new Retorno<Item>() {
            @Override
            public void ok(Item item) {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }
                if (item != null) {
                    abrirFicha(activity, codigo);
                } else {
                    naoCadastrado(activity, codigo);
                }
            }

            @Override
            public void erro(String mensagem) {
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    Toast.makeText(activity, mensagem, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private static void naoCadastrado(Activity activity, String codigo) {
        if (!Sessao.ehAlmoxarife()) {
            Toast.makeText(activity, R.string.item_nao_cadastrado_solicitante, Toast.LENGTH_LONG).show();
            return;
        }
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.item_nao_cadastrado_titulo)
                .setMessage(activity.getString(R.string.item_nao_cadastrado_pergunta, codigo))
                .setPositiveButton(R.string.cadastrar, (dialogo, botao) -> {
                    Intent intent = new Intent(activity, ItemFormActivity.class);
                    intent.putExtra(ItemFormActivity.EXTRA_CODIGO, codigo);
                    activity.startActivity(intent);
                })
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }
}
