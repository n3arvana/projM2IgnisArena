package com.eventos.dao;

import com.eventos.model.Comprovante;

import java.util.Optional;

public interface ComprovanteDAO extends GenericDAO<Comprovante, Integer> {

    Optional<Comprovante> consultarPorBilhete(Integer idBilhete);

    Optional<Comprovante> consultarPorCodigoQR(String codigoQR);
}
