package com.eventos;

import com.eventos.command.CommandInvoker;
import com.eventos.controller.BilheteController;
import com.eventos.controller.ClienteController;
import com.eventos.controller.EventoController;
import com.eventos.dao.BilheteDAO;
import com.eventos.dao.ClienteDAO;
import com.eventos.dao.ComprovanteDAO;
import com.eventos.dao.EventoDAO;
import com.eventos.dao.DatabaseInitializer;
import com.eventos.dao.impl.BilheteDAOJDBC;
import com.eventos.dao.impl.ClienteDAOJDBC;
import com.eventos.dao.impl.ComprovanteDAOJDBC;
import com.eventos.dao.impl.EventoDAOJDBC;
import com.eventos.view.MenuView;

/**
 * Composition root: monta as dependências concretas (JDBC) e as
 * injeta nos Controllers via as interfaces DAO. É o único lugar
 * do projeto que conhece as implementações concretas.
 */
public class Main {

    public static void main(String[] args) {
        DatabaseInitializer.inicializar();

        EventoDAO eventoDAO = new EventoDAOJDBC();
        ClienteDAO clienteDAO = new ClienteDAOJDBC();
        BilheteDAO bilheteDAO = new BilheteDAOJDBC();
        ComprovanteDAO comprovanteDAO = new ComprovanteDAOJDBC();

        EventoController eventoController = new EventoController(eventoDAO);
        ClienteController clienteController = new ClienteController(clienteDAO);
        BilheteController bilheteController = new BilheteController(
                bilheteDAO, eventoDAO, comprovanteDAO, new CommandInvoker());

        MenuView view = new MenuView(eventoController, clienteController, bilheteController);
        view.iniciar();
    }
}
