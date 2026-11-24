package com.eventos.dao;

import com.eventos.model.Cliente;

import java.util.Optional;

public interface ClienteDAO extends GenericDAO<Cliente, Integer> {

    Optional<Cliente> consultarPorCpf(String cpf);
}
