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

    /** Descrição completa da compra, montada pelos Decorators (ex: "Ingresso VIP (lote 1) + Jersey ..."). */
    public String getDescricao() {
        return descricao;
    }

    /** Valor final pago: ingresso (com preço do lote) mais todos os adicionais. */
    public BigDecimal getValorTotal() {
        return valorTotal;
    }
}
