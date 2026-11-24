package com.eventos.decorator;

import com.eventos.model.TipoAdicional;

import java.math.BigDecimal;

/** DECORATOR - ConcreteDecorator: adiciona uma Jersey (vestuário esportivo) ao ingresso. */
public class JerseyDecorator extends AdicionalDecorator {

    private static final BigDecimal VALOR = new BigDecimal("119.90");

    public JerseyDecorator(ItemIngresso item) {
        super(item);
    }

    @Override
    public TipoAdicional getTipo() {
        return TipoAdicional.JERSEY;
    }

    @Override
    public String getDescricaoAdicional() {
        return "Jersey (à sua escolha)";
    }

    @Override
    public BigDecimal getValorAdicional() {
        return VALOR;
    }
}
