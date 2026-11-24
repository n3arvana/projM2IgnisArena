package com.eventos.decorator;

import com.eventos.model.TipoAdicional;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * DECORATOR - Decorator abstrato.
 *
 * Implementa ItemIngresso e guarda uma referência para outro ItemIngresso
 * (o item decorado). Ao ser consultado, delega ao item decorado e acrescenta
 * a sua própria contribuição (descrição e valor). Cada adicional concreto só
 * precisa dizer quem é, como se chama e quanto custa.
 */
public abstract class AdicionalDecorator implements ItemIngresso {

    private static final String SEPARADOR = " + ";

    private final ItemIngresso item;

    protected AdicionalDecorator(ItemIngresso item) {
        this.item = Objects.requireNonNull(item, "item");
    }

    public abstract TipoAdicional getTipo();

    public abstract String getDescricaoAdicional();

    public abstract BigDecimal getValorAdicional();

    @Override
    public String getDescricao() {
        return item.getDescricao() + SEPARADOR + getDescricaoAdicional();
    }

    @Override
    public BigDecimal getValor() {
        return item.getValor().add(getValorAdicional());
    }
}
