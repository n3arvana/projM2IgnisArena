package com.eventos.dao;

import java.util.List;
import java.util.Optional;

/**
 * Contrato comum às DAOs do projeto (padrão DAO).
 * Controllers dependem desta interface, nunca da implementação JDBC.
 */
public interface GenericDAO<T, ID> {

    T inserir(T entidade);

    void atualizar(T entidade);

    void deletar(ID id);

    Optional<T> consultarPorId(ID id);

    List<T> consultarTodos();
}
