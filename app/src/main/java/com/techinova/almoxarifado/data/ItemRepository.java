package com.techinova.almoxarifado.data;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.techinova.almoxarifado.model.Item;
import com.techinova.almoxarifado.util.MensagensErro;

import java.util.HashMap;
import java.util.Map;

public final class ItemRepository {

    public static final String COLECAO = "itens";
    public static final String ERRO_DUPLICADO = "Já existe um item com este código de barras.";

    private ItemRepository() {
    }

    /** Busca um item pelo código. Devolve null em ok() se ele não existir. */
    public static void buscar(String codigo, Retorno<Item> retorno) {
        FirebaseFirestore.getInstance().collection(COLECAO).document(codigo).get()
                .addOnSuccessListener(doc -> retorno.ok(doc.exists() ? Item.de(doc) : null))
                .addOnFailureListener(e -> retorno.erro(MensagensErro.traduzir(e)));
    }

    /** Cria o item numa transação: se o código já existir, nada é alterado. */
    public static void criar(Item item, Retorno<Void> retorno) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference ref = db.collection(COLECAO).document(item.getCodigo());
        String uid = FirebaseAuth.getInstance().getUid();

        db.runTransaction(transacao -> {
            if (transacao.get(ref).exists()) {
                return ERRO_DUPLICADO;
            }
            Map<String, Object> dados = new HashMap<>();
            dados.put("descricao", item.getDescricao());
            dados.put("unidade", item.getUnidade());
            dados.put("local", item.getLocal());
            dados.put("saldo", item.getSaldo());
            dados.put("minimo", item.getMinimo());
            dados.put("criadoPorUid", uid);
            dados.put("criadoEm", FieldValue.serverTimestamp());
            dados.put("atualizadoEm", FieldValue.serverTimestamp());
            transacao.set(ref, dados);
            return (String) null;
        }).addOnSuccessListener(erro -> {
            if (erro == null) {
                retorno.ok(null);
            } else {
                retorno.erro(erro);
            }
        }).addOnFailureListener(e -> retorno.erro(MensagensErro.traduzir(e)));
    }
}
