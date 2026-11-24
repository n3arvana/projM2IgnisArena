package com.eventos.controller;

import com.eventos.dao.ClienteDAO;
import com.eventos.model.Cliente;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ClienteController {

    private final ClienteDAO clienteDAO;

    public ClienteController(ClienteDAO clienteDAO) {
        this.clienteDAO = clienteDAO;
    }

    public Cliente cadastrar(String nome, String cpf, String email, String telefone,
                              LocalDate dataNascimento, String endereco) {
        Cliente cliente = new Cliente(null, nome, cpf, email, telefone, dataNascimento, endereco);
        return clienteDAO.inserir(cliente);
    }

    public Cliente atualizar(Integer idCliente, String nome, String cpf, String email,
                              String telefone, LocalDate dataNascimento, String endereco) {
        Cliente cliente = new Cliente(idCliente, nome, cpf, email, telefone, dataNascimento, endereco);
        clienteDAO.atualizar(cliente);
        return cliente;
    }

    public void deletar(Integer idCliente) {
        clienteDAO.deletar(idCliente);
    }

    public Optional<Cliente> consultarPorId(Integer idCliente) {
        return clienteDAO.consultarPorId(idCliente);
    }

    public List<Cliente> consultarTodos() {
        return clienteDAO.consultarTodos();
    }
}
