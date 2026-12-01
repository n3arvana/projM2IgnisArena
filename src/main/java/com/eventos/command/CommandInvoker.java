package com.eventos.command;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CommandInvoker {

    private final List<String> historico = new ArrayList<>();

    public <T> T executar(Command<T> command) {
        T resultado = command.executar();
        historico.add(LocalDateTime.now() + " -> " + command.getClass().getSimpleName());
        return resultado;
    }

    public List<String> getHistorico() {
        return Collections.unmodifiableList(historico);
    }
}
