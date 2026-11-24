package com.eventos.model;

public class BilheteVIP extends Bilhete {

    public BilheteVIP() {
        super(TipoBilhete.VIP);
    }

    @Override
    public double getMultiplicadorPreco() {
        return 1.8;
    }
}
