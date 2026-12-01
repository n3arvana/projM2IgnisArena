package com.eventos.command;

public interface Command<T> {

    T executar();
}
