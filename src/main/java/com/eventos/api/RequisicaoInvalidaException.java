package com.eventos.api;

/** Dado inválido enviado pelo cliente da API (resulta em HTTP 400). */
public class RequisicaoInvalidaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RequisicaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
