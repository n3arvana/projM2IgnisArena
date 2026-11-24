package com.eventos.model;

public class BilhetePista extends Bilhete {

    public BilhetePista() {
        super(TipoBilhete.PISTA);
    }

    @Override
    public double getMultiplicadorPreco() {
        return 1.0;
    }
}
