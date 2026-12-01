package com.techinova.almoxarifado.data;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.techinova.almoxarifado.util.MensagensErro;
import com.techinova.almoxarifado.util.RegrasEstoque;
import com.techinova.almoxarifado.util.Sessao;

import java.util.HashMap;
import java.util.Map;

public final class EstoqueRepository {

    public static final String COLECAO_MOVIMENTOS = "movimentos";
    public static final String TIPO_ENTRADA = "entrada";
    public static final String TIPO_SAIDA = "saida";

    private EstoqueRepository() {
    }

    /**
     * Soma a quantidade ao saldo e grava o movimento de entrada, tudo na mesma transação:
     * ou grava os dois ou nenhum.
     */
    public static void registrarEntrada(String codigo, long quantidade, Retorno<Long> retorno) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference itemRef = db.collection(ItemRepository.COLECAO).document(codigo);
        DocumentReference movimentoRef = db.collection(COLECAO_MOVIMENTOS).document();
        String uid = FirebaseAuth.getInstance().getUid();
        String nome = Sessao.getNome();

        db.runTransaction(transacao -> {
            DocumentSnapshot item = transacao.get(itemRef);
            if (!item.exists()) {
                return ResultadoEstoque.recusado("Item não encontrado.");
            }
            Long saldoAtual = item.getLong("saldo");
            long saldo = saldoAtual == null ? 0 : saldoAtual;
            if (!RegrasEstoque.podeReceber(saldo, quantidade)) {
                return ResultadoEstoque.recusado("Quantidade inválida para esta entrada.");
            }
            long novoSaldo = RegrasEstoque.entrada(saldo, quantidade);

            transacao.update(itemRef, "saldo", novoSaldo, "atualizadoEm", FieldValue.serverTimestamp());
            transacao.set(movimentoRef, movimento(codigo, item.getString("descricao"),
                    TIPO_ENTRADA, quantidade, novoSaldo, uid, nome, null));
            return ResultadoEstoque.sucesso(novoSaldo);
        }).addOnSuccessListener(resultado -> {
            if (resultado.sucesso()) {
                retorno.ok(resultado.getNovoSaldo());
            } else {
                retorno.erro(resultado.getErro());
            }
        }).addOnFailureListener(e -> retorno.erro(MensagensErro.traduzir(e)));
    }

    /** Monta o documento de movimento (usado por entradas e, depois, por saídas). */
    public static Map<String, Object> movimento(String itemId, String itemDescricao, String tipo,
                                                long quantidade, long saldoApos, String uid,
                                                String usuarioNome, String requisicaoId) {
        Map<String, Object> dados = new HashMap<>();
        dados.put("itemId", itemId);
        dados.put("itemDescricao", itemDescricao == null ? "" : itemDescricao);
        dados.put("tipo", tipo);
        dados.put("quantidade", quantidade);
        dados.put("saldoApos", saldoApos);
        dados.put("uid", uid);
        dados.put("usuarioNome", usuarioNome == null ? "" : usuarioNome);
        if (requisicaoId != null) {
            dados.put("requisicaoId", requisicaoId);
        }
        dados.put("data", FieldValue.serverTimestamp());
        return dados;
    }
}
