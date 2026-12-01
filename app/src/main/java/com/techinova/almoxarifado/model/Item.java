package com.techinova.almoxarifado.model;

import com.google.firebase.firestore.DocumentSnapshot;
import com.techinova.almoxarifado.util.RegrasEstoque;

/** Item do almoxarifado. O id do documento é o código de barras. */
public class Item {

    private final String codigo;
    private final String descricao;
    private final String unidade;
    private final String local;
    private final long saldo;
    private final long minimo;

    public Item(String codigo, String descricao, String unidade, String local, long saldo, long minimo) {
        this.codigo = codigo;
        this.descricao = descricao;
        this.unidade = unidade;
        this.local = local;
        this.saldo = saldo;
        this.minimo = minimo;
    }

    public static Item de(DocumentSnapshot doc) {
        return new Item(
                doc.getId(),
                texto(doc.getString("descricao")),
                texto(doc.getString("unidade")),
                texto(doc.getString("local")),
                numero(doc.getLong("saldo")),
                numero(doc.getLong("minimo")));
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }

    private static long numero(Long valor) {
        return valor == null ? 0 : valor;
    }

    public boolean abaixoDoMinimo() {
        return RegrasEstoque.abaixoDoMinimo(saldo, minimo);
    }

    public long getFalta() {
        return RegrasEstoque.falta(saldo, minimo);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getUnidade() {
        return unidade;
    }

    public String getLocal() {
        return local;
    }

    public long getSaldo() {
        return saldo;
    }

    public long getMinimo() {
        return minimo;
    }
}
