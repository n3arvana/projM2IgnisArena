package com.eventos.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Adicional efetivamente comprado junto com um Bilhete (relação 1:n,
 * o adicional não existe sem o bilhete). O valor é gravado no momento
 * da compra, assim uma mudança futura de preço não altera o histórico.
 */
public class AdicionalBilhete {

    private final TipoAdicional tipo;
    private final BigDecimal valor;

    public AdicionalBilhete(TipoAdicional tipo, BigDecimal valor) {
        this.tipo = Objects.requireNonNull(tipo, "tipo");
        this.valor = Objects.requireNonNull(valor, "valor");
    }

    public TipoAdicional getTipo() {
        return tipo;
    }

    public BigDecimal getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return "AdicionalBilhete{tipo=" + tipo + ", valor=" + valor + '}';
    }
}
