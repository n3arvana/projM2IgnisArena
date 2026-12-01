package com.eventos.command;

import com.eventos.model.Bilhete;
import com.eventos.model.Comprovante;

import java.math.BigDecimal;

public class EmitirBilheteResultado {

    private final Bilhete bilhete;
    private final Comprovante comprovante;
    private final String descricao;
    private final BigDecimal valorTotal;

    public EmitirBilheteResultado(Bilhete bilhete, Comprovante comprovante,
                                   String descricao, BigDecimal valorTotal) {
        this.bilhete = bilhete;
        this.comprovante = comprovante;
        this.descricao = descricao;
        this.valorTotal = valorTotal;
    }

    public Bilhete getBilhete() {
        return bilhete;
    }

    public Comprovante getComprovante() {
        return comprovante;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }
}
