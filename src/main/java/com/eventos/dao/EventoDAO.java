package com.eventos.dao;

import com.eventos.model.Evento;

public interface EventoDAO extends GenericDAO<Evento, Integer> {

    void atualizarCapacidadeDisponivel(Integer idEvento, int novaCapacidade);
}
