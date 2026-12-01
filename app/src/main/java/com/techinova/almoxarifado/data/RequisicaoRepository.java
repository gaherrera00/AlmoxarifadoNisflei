package com.techinova.almoxarifado.data;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.techinova.almoxarifado.model.Requisicao;
import com.techinova.almoxarifado.util.MensagensErro;
import com.techinova.almoxarifado.util.Sessao;

import java.util.HashMap;
import java.util.Map;

public final class RequisicaoRepository {

    public static final String COLECAO = "requisicoes";

    private RequisicaoRepository() {
    }

    /** Cria uma requisição pendente em nome do solicitante logado. */
    public static void criar(String itemId, String itemDescricao, String unidade, long quantidade,
                             Retorno<Void> retorno) {
        Map<String, Object> dados = new HashMap<>();
        dados.put("itemId", itemId);
        dados.put("itemDescricao", itemDescricao);
        dados.put("unidade", unidade);
        dados.put("quantidade", quantidade);
        dados.put("solicitanteUid", FirebaseAuth.getInstance().getUid());
        dados.put("solicitanteNome", Sessao.getNome() == null ? "" : Sessao.getNome());
        dados.put("status", Requisicao.PENDENTE);
        dados.put("data", FieldValue.serverTimestamp());

        FirebaseFirestore.getInstance().collection(COLECAO).add(dados)
                .addOnSuccessListener(ref -> retorno.ok(null))
                .addOnFailureListener(e -> retorno.erro(MensagensErro.traduzir(e)));
    }
}
