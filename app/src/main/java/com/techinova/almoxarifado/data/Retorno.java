package com.techinova.almoxarifado.data;

/** Resultado assíncrono de uma operação nos repositórios. A mensagem de erro já vem em português. */
public interface Retorno<T> {

    void ok(T resultado);

    void erro(String mensagem);
}
