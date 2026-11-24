package com.eventos.command;

/**
 * COMMAND: contrato para encapsular uma operação/requisição
 * como objeto. Permite log de execução, fila de comandos,
 * ou até desfazer (undo), se necessário no futuro.
 */
public interface Command<T> {

    T executar();
}
