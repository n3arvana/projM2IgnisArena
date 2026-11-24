package com.eventos.model;

public class BilheteCamarote extends Bilhete {

    public BilheteCamarote() {
        super(TipoBilhete.CAMAROTE);
    }

    @Override
    public double getMultiplicadorPreco() {
        return 3.0;
    }
}
