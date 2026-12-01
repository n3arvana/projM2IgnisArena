package com.eventos.model;

import java.math.BigDecimal;

public record OpcaoAdicional(TipoAdicional tipo, String descricao, BigDecimal valor) {
}
