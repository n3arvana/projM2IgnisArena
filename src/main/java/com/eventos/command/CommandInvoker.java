package com.eventos.command;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Invoker do padrão Command: desacopla quem solicita a operação
 * (Controller) de quem sabe executá-la (Command concreto), e
 * mantém um histórico simples de execuções.
 */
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
