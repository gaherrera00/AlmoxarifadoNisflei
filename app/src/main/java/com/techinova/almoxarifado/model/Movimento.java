package com.techinova.almoxarifado.model;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.Date;

public class Movimento {

    private final String id;
    private final String tipo;
    private final long quantidade;
    private final long saldoApos;
    private final String usuarioNome;
    private final Date data;

    public Movimento(String id, String tipo, long quantidade, long saldoApos, String usuarioNome, Date data) {
        this.id = id;
        this.tipo = tipo;
        this.quantidade = quantidade;
        this.saldoApos = saldoApos;
        this.usuarioNome = usuarioNome;
        this.data = data;
    }

    public static Movimento de(DocumentSnapshot doc) {
        Timestamp carimbo = doc.getTimestamp("data", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE);
        Long quantidade = doc.getLong("quantidade");
        Long saldoApos = doc.getLong("saldoApos");
        String tipo = doc.getString("tipo");
        String usuario = doc.getString("usuarioNome");
        return new Movimento(doc.getId(),
                tipo == null ? "" : tipo,
                quantidade == null ? 0 : quantidade,
                saldoApos == null ? 0 : saldoApos,
                usuario == null ? "" : usuario,
                carimbo == null ? null : carimbo.toDate());
    }

    public String getId() {
        return id;
    }

    public String getTipo() {
        return tipo;
    }

    public long getQuantidade() {
        return quantidade;
    }

    public long getSaldoApos() {
        return saldoApos;
    }

    public String getUsuarioNome() {
        return usuarioNome;
    }

    public Date getData() {
        return data;
    }

    public boolean entrada() {
        return "entrada".equals(tipo);
    }
}
