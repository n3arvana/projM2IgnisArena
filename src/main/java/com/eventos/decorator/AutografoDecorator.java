package com.eventos.decorator;

import com.eventos.model.TipoAdicional;

import java.math.BigDecimal;

/** DECORATOR - ConcreteDecorator: adiciona o autógrafo de um jogador ao final da série. */
public class AutografoDecorator extends AdicionalDecorator {

    private static final BigDecimal VALOR = new BigDecimal("59.90");

    public AutografoDecorator(ItemIngresso item) {
        super(item);
    }

    @Override
    public TipoAdicional getTipo() {
        return TipoAdicional.AUTOGRAFO;
    }

    @Override
    public String getDescricaoAdicional() {
        return "Autógrafo do Jogador";
    }

    @Override
    public BigDecimal getValorAdicional() {
        return VALOR;
    }
}
