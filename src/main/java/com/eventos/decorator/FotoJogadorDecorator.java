package com.eventos.decorator;

import com.eventos.model.TipoAdicional;

import java.math.BigDecimal;

public class FotoJogadorDecorator extends AdicionalDecorator {

    private static final BigDecimal VALOR = new BigDecimal("89.90");

    public FotoJogadorDecorator(ItemIngresso item) {
        super(item);
    }

    @Override
    public TipoAdicional getTipo() {
        return TipoAdicional.FOTO_JOGADOR;
    }

    @Override
    public String getDescricaoAdicional() {
        return "Foto com Jogador";
    }

    @Override
    public BigDecimal getValorAdicional() {
        return VALOR;
    }
}
