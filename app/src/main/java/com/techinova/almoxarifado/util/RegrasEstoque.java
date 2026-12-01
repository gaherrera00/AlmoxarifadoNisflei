package com.techinova.almoxarifado.util;

/** Regras de saldo de estoque, sem dependência do Android (testáveis na JVM). */
public final class RegrasEstoque {

    public static final long SALDO_MAXIMO = 999_999_999L;

    private RegrasEstoque() {
    }

    /** Uma entrada é válida se a quantidade for positiva e o novo saldo não passar do limite. */
    public static boolean podeReceber(long saldo, long quantidade) {
        return quantidade > 0 && saldo >= 0 && saldo + quantidade <= SALDO_MAXIMO;
    }

    /** Abaixo do mínimo = saldo estritamente menor que o estoque mínimo. */
    public static boolean abaixoDoMinimo(long saldo, long minimo) {
        return saldo < minimo;
    }

    /** Quanto falta para chegar ao mínimo (0 se já está no mínimo ou acima). */
    public static long falta(long saldo, long minimo) {
        return Math.max(0, minimo - saldo);
    }

    /** Uma saída só é válida se a quantidade for positiva e o saldo nunca ficar negativo. */
    public static boolean podeBaixar(long saldo, long quantidade) {
        return quantidade > 0 && saldo >= quantidade;
    }

    public static long saida(long saldo, long quantidade) {
        if (!podeBaixar(saldo, quantidade)) {
            throw new IllegalArgumentException("Saída inválida: saldo=" + saldo + ", quantidade=" + quantidade);
        }
        return saldo - quantidade;
    }

    public static long entrada(long saldo, long quantidade) {
        if (!podeReceber(saldo, quantidade)) {
            throw new IllegalArgumentException("Entrada inválida: saldo=" + saldo + ", quantidade=" + quantidade);
        }
        return saldo + quantidade;
    }
}
