package com.eventos.dao;

import com.eventos.model.Evento;

public interface EventoDAO extends GenericDAO<Evento, Integer> {

    /** Persiste apenas a capacidade disponível atualizada (usado na automação de venda). */
    void atualizarCapacidadeDisponivel(Integer idEvento, int novaCapacidade);
}
