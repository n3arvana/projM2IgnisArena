package com.eventos.controller;

import com.eventos.command.CancelarBilheteCommand;
import com.eventos.command.CheckInCommand;
import com.eventos.command.CommandInvoker;
import com.eventos.command.EmitirBilheteCommand;
import com.eventos.command.EmitirBilheteResultado;
import com.eventos.dao.BilheteDAO;
import com.eventos.dao.ComprovanteDAO;
import com.eventos.dao.EventoDAO;
import com.eventos.decorator.AdicionalDecoratorFactory;
import com.eventos.model.Bilhete;
import com.eventos.model.Comprovante;
import com.eventos.model.OpcaoAdicional;
import com.eventos.model.TipoAdicional;
import com.eventos.model.TipoBilhete;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class BilheteController {

    private final BilheteDAO bilheteDAO;
    private final EventoDAO eventoDAO;
    private final ComprovanteDAO comprovanteDAO;
    private final CommandInvoker invoker;

    public BilheteController(BilheteDAO bilheteDAO, EventoDAO eventoDAO,
                              ComprovanteDAO comprovanteDAO, CommandInvoker invoker) {
        this.bilheteDAO = bilheteDAO;
        this.eventoDAO = eventoDAO;
        this.comprovanteDAO = comprovanteDAO;
        this.invoker = invoker;
    }

    public EmitirBilheteResultado emitir(Integer idEvento, Integer idCliente, TipoBilhete tipo) {
        return emitir(idEvento, idCliente, tipo, List.of());
    }

    public EmitirBilheteResultado emitir(Integer idEvento, Integer idCliente, TipoBilhete tipo,
                                          Collection<TipoAdicional> adicionais) {
        EmitirBilheteCommand command = new EmitirBilheteCommand(
                eventoDAO, bilheteDAO, comprovanteDAO, idEvento, idCliente, tipo, adicionais);
        return invoker.executar(command);
    }

    public List<OpcaoAdicional> listarAdicionaisDisponiveis() {
        return AdicionalDecoratorFactory.catalogo();
    }

    public Bilhete cancelar(Integer idBilhete) {
        CancelarBilheteCommand command = new CancelarBilheteCommand(bilheteDAO, eventoDAO, idBilhete);
        return invoker.executar(command);
    }

    public Comprovante realizarCheckIn(String codigoQR) {
        CheckInCommand command = new CheckInCommand(comprovanteDAO, bilheteDAO, codigoQR);
        return invoker.executar(command);
    }

    public Optional<Comprovante> consultarComprovante(Integer idBilhete) {
        return comprovanteDAO.consultarPorBilhete(idBilhete);
    }

    public void deletar(Integer idBilhete) {
        bilheteDAO.deletar(idBilhete);
    }

    public Optional<Bilhete> consultarPorId(Integer idBilhete) {
        return bilheteDAO.consultarPorId(idBilhete);
    }

    public List<Bilhete> consultarTodos() {
        return bilheteDAO.consultarTodos();
    }

    public List<Bilhete> consultarPorEvento(Integer idEvento) {
        return bilheteDAO.consultarPorEvento(idEvento);
    }
}
