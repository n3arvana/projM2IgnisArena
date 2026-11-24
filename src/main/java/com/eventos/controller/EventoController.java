package com.eventos.controller;

import com.eventos.builder.EventoBuilder;
import com.eventos.dao.EventoDAO;
import com.eventos.model.Evento;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * MVC - Controller: orquestra Builder + DAO, sem conter regra de
 * acesso a dados (isso fica na DAO) nem lógica de apresentação
 * (isso fica na View).
 */
public class EventoController {

    private final EventoDAO eventoDAO;

    public EventoController(EventoDAO eventoDAO) {
        this.eventoDAO = eventoDAO;
    }

    public Evento cadastrar(String nome, String jogo, LocalDateTime dataHora, String local,
                             String endereco, int capacidadeTotal, double precoBase) {
        Evento evento = new EventoBuilder()
                .nome(nome)
                .jogo(jogo)
                .dataHora(dataHora)
                .local(local)
                .endereco(endereco)
                .capacidadeTotal(capacidadeTotal)
                .precoBase(precoBase)
                .build();

        return eventoDAO.inserir(evento);
    }

    /**
     * Atualiza os dados editáveis do evento, recalculando a capacidade
     * disponível proporcionalmente caso a capacidade total mude
     * (preservando a quantidade de bilhetes já vendidos).
     */
    public Evento atualizar(Integer idEvento, String nome, String jogo, LocalDateTime dataHora,
                             String local, String endereco, int capacidadeTotal, double precoBase) {
        Evento existente = buscarOuFalhar(idEvento);

        int vendidos = existente.getCapacidadeTotal() - existente.getCapacidadeDisponivel();
        int novaCapacidadeDisponivel = Math.max(0, capacidadeTotal - vendidos);

        existente.setNome(nome);
        existente.setJogo(jogo);
        existente.setDataHora(dataHora);
        existente.setLocal(local);
        existente.setEndereco(endereco);
        existente.setCapacidadeTotal(capacidadeTotal);
        existente.setCapacidadeDisponivel(novaCapacidadeDisponivel);
        existente.setPrecoBase(precoBase);

        eventoDAO.atualizar(existente);
        return existente;
    }

    private Evento buscarOuFalhar(Integer idEvento) {
        return eventoDAO.consultarPorId(idEvento)
                .orElseThrow(() -> new IllegalArgumentException("Evento não encontrado: " + idEvento));
    }

    public void deletar(Integer idEvento) {
        eventoDAO.deletar(idEvento);
    }

    public Optional<Evento> consultarPorId(Integer idEvento) {
        return eventoDAO.consultarPorId(idEvento);
    }

    public List<Evento> consultarTodos() {
        return eventoDAO.consultarTodos();
    }
}
