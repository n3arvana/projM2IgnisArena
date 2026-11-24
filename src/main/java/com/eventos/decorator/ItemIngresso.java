package com.eventos.decorator;

import java.math.BigDecimal;

/**
 * DECORATOR - Component.
 *
 * Contrato comum ao ingresso base e a todos os adicionais que o "embrulham".
 * Quem consome um ItemIngresso não precisa saber se está diante do ingresso
 * puro ou de um ingresso já decorado com vários adicionais.
 *
 * Implementado em Java puro, sem framework (requisito do projeto M2).
 */
public interface ItemIngresso {

    String getDescricao();

    BigDecimal getValor();
}
