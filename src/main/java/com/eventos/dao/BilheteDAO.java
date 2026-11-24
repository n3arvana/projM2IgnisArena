package com.eventos.dao;

import com.eventos.model.Bilhete;

import java.util.List;

public interface BilheteDAO extends GenericDAO<Bilhete, Integer> {

    List<Bilhete> consultarPorEvento(Integer idEvento);

    List<Bilhete> consultarPorCliente(Integer idCliente);
}
