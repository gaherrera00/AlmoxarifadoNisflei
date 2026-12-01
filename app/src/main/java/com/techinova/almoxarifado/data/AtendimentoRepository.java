package com.techinova.almoxarifado.data;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.techinova.almoxarifado.model.Requisicao;
import com.techinova.almoxarifado.util.MensagensErro;
import com.techinova.almoxarifado.util.RegrasEstoque;
import com.techinova.almoxarifado.util.Sessao;

public final class AtendimentoRepository {

    private AtendimentoRepository() {
    }

    /**
     * Atende uma requisição numa única transação: confere se ainda está pendente, confere o saldo,
     * baixa o item, grava a saída no histórico e marca a requisição como atendida.
     * Se qualquer conferência falhar, nada é gravado.
     */
    public static void atender(String requisicaoId, Retorno<Long> retorno) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference requisicaoRef = db.collection(RequisicaoRepository.COLECAO).document(requisicaoId);
        DocumentReference movimentoRef = db.collection(EstoqueRepository.COLECAO_MOVIMENTOS).document();
        String uid = FirebaseAuth.getInstance().getUid();
        String nome = Sessao.getNome();

        db.runTransaction(transacao -> {
            DocumentSnapshot requisicao = transacao.get(requisicaoRef);
            if (!requisicao.exists()) {
                return ResultadoEstoque.recusado("Requisição não encontrada.");
            }
            if (!Requisicao.PENDENTE.equals(requisicao.getString("status"))) {
                return ResultadoEstoque.recusado("Esta requisição já foi atendida.");
            }

            String itemId = requisicao.getString("itemId");
            Long pedido = requisicao.getLong("quantidade");
            if (itemId == null || pedido == null) {
                return ResultadoEstoque.recusado("Requisição com dados inválidos.");
            }

            DocumentReference itemRef = db.collection(ItemRepository.COLECAO).document(itemId);
            DocumentSnapshot item = transacao.get(itemRef);
            if (!item.exists()) {
                return ResultadoEstoque.recusado("O item desta requisição não existe mais.");
            }
            Long saldoAtual = item.getLong("saldo");
            long saldo = saldoAtual == null ? 0 : saldoAtual;
            String unidade = item.getString("unidade") == null ? "" : item.getString("unidade");

            if (!RegrasEstoque.podeBaixar(saldo, pedido)) {
                return ResultadoEstoque.recusado("Saldo insuficiente: disponível " + saldo + " "
                        + unidade + ", solicitado " + pedido + ".");
            }
            long novoSaldo = RegrasEstoque.saida(saldo, pedido);

            transacao.update(itemRef, "saldo", novoSaldo, "atualizadoEm", FieldValue.serverTimestamp());
            transacao.set(movimentoRef, EstoqueRepository.movimento(itemId, item.getString("descricao"),
                    EstoqueRepository.TIPO_SAIDA, pedido, novoSaldo, uid, nome, requisicaoId));
            transacao.update(requisicaoRef,
                    "status", Requisicao.ATENDIDA,
                    "atendidoEm", FieldValue.serverTimestamp(),
                    "atendidoPorUid", uid,
                    "atendidoPorNome", nome == null ? "" : nome);
            return ResultadoEstoque.sucesso(novoSaldo);
        }).addOnSuccessListener(resultado -> {
            if (resultado.sucesso()) {
                retorno.ok(resultado.getNovoSaldo());
            } else {
                retorno.erro(resultado.getErro());
            }
        }).addOnFailureListener(e -> retorno.erro(MensagensErro.traduzir(e)));
    }
}
