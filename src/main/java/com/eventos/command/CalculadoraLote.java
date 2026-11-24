package com.eventos.command;

import com.eventos.model.Evento;

/**
 * Regra de negócio automatizada: define o lote e o multiplicador
 * de preço conforme o percentual já vendido do evento.
 * Extraída em classe própria para manter EmitirBilheteCommand
 * enxuto (Object Calisthenics: uma responsabilidade por classe).
 */
public class CalculadoraLote {

    private static final double LIMITE_LOTE_1 = 50.0;
    private static final double LIMITE_LOTE_2 = 80.0;

    private static final double MULTIPLICADOR_LOTE_1 = 1.00;
    private static final double MULTIPLICADOR_LOTE_2 = 1.15;
    private static final double MULTIPLICADOR_LOTE_3 = 1.35;

    public int calcularLote(Evento evento) {
        double percentualVendido = evento.percentualVendido();
        return loteParaPercentual(percentualVendido);
    }

    public double calcularMultiplicador(int lote) {
        return multiplicadorParaLote(lote);
    }

    private int loteParaPercentual(double percentualVendido) {
        boolean aindaNoLote1 = percentualVendido < LIMITE_LOTE_1;
        boolean aindaNoLote2 = percentualVendido < LIMITE_LOTE_2;
        return aindaNoLote1 ? 1 : (aindaNoLote2 ? 2 : 3);
    }

    private double multiplicadorParaLote(int lote) {
        switch (lote) {
            case 1:
                return MULTIPLICADOR_LOTE_1;
            case 2:
                return MULTIPLICADOR_LOTE_2;
            case 3:
                return MULTIPLICADOR_LOTE_3;
            default:
                throw new IllegalArgumentException("Lote inválido: " + lote);
        }
    }
}
