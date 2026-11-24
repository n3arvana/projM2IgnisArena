package com.eventos.decorator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * DECORATOR - ConcreteComponent.
 *
 * O ingresso "puro", sem nenhum adicional. É o objeto que os decorators
 * vão embrulhando, um por cima do outro.
 */
public class IngressoBase implements ItemIngresso {

    private static final int CASAS_DECIMAIS = 2;

    private final String descricao;
    private final BigDecimal valor;

    public IngressoBase(String descricao, BigDecimal valor) {
        this.descricao = Objects.requireNonNull(descricao, "descricao");
        this.valor = Objects.requireNonNull(valor, "valor")
                .setScale(CASAS_DECIMAIS, RoundingMode.HALF_UP);
    }

    @Override
    public String getDescricao() {
        return descricao;
    }

    @Override
    public BigDecimal getValor() {
        return valor;
    }
}
