package com.eventos.model;

import java.math.BigDecimal;

/**
 * Item do catálogo de adicionais oferecido na hora da compra
 * (usado para o front-end listar as opções com seus preços).
 */
public record OpcaoAdicional(TipoAdicional tipo, String descricao, BigDecimal valor) {
}
