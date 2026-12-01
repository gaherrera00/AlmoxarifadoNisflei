package com.techinova.almoxarifado.data;

/** Resultado de uma transação de estoque: ou deu certo (novo saldo) ou foi recusada (mensagem). */
public final class ResultadoEstoque {

    private final String erro;
    private final long novoSaldo;

    private ResultadoEstoque(String erro, long novoSaldo) {
        this.erro = erro;
        this.novoSaldo = novoSaldo;
    }

    public static ResultadoEstoque sucesso(long novoSaldo) {
        return new ResultadoEstoque(null, novoSaldo);
    }

    public static ResultadoEstoque recusado(String mensagem) {
        return new ResultadoEstoque(mensagem, 0);
    }

    public boolean sucesso() {
        return erro == null;
    }

    public String getErro() {
        return erro;
    }

    public long getNovoSaldo() {
        return novoSaldo;
    }
}
