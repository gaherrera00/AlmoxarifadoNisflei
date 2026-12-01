package com.techinova.almoxarifado.model;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.Date;

public class Requisicao {

    public static final String PENDENTE = "pendente";
    public static final String ATENDIDA = "atendida";

    private final String id;
    private final String itemId;
    private final String itemDescricao;
    private final String unidade;
    private final long quantidade;
    private final String solicitanteNome;
    private final String status;
    private final Date data;

    public Requisicao(String id, String itemId, String itemDescricao, String unidade, long quantidade,
                      String solicitanteNome, String status, Date data) {
        this.id = id;
        this.itemId = itemId;
        this.itemDescricao = itemDescricao;
        this.unidade = unidade;
        this.quantidade = quantidade;
        this.solicitanteNome = solicitanteNome;
        this.status = status;
        this.data = data;
    }

    public static Requisicao de(DocumentSnapshot doc) {
        Timestamp carimbo = doc.getTimestamp("data", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE);
        Long quantidade = doc.getLong("quantidade");
        return new Requisicao(
                doc.getId(),
                texto(doc.getString("itemId")),
                texto(doc.getString("itemDescricao")),
                texto(doc.getString("unidade")),
                quantidade == null ? 0 : quantidade,
                texto(doc.getString("solicitanteNome")),
                texto(doc.getString("status")),
                carimbo == null ? null : carimbo.toDate());
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }

    public String getId() {
        return id;
    }

    public String getItemId() {
        return itemId;
    }

    public String getItemDescricao() {
        return itemDescricao;
    }

    public String getUnidade() {
        return unidade;
    }

    public long getQuantidade() {
        return quantidade;
    }

    public String getSolicitanteNome() {
        return solicitanteNome;
    }

    public String getStatus() {
        return status;
    }

    public Date getData() {
        return data;
    }

    public boolean pendente() {
        return PENDENTE.equals(status);
    }
}
