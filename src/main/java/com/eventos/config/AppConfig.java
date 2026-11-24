package com.eventos.config;

import com.eventos.command.CommandInvoker;
import com.eventos.controller.BilheteController;
import com.eventos.controller.ClienteController;
import com.eventos.controller.EventoController;
import com.eventos.dao.BilheteDAO;
import com.eventos.dao.ClienteDAO;
import com.eventos.dao.ComprovanteDAO;
import com.eventos.dao.EventoDAO;
import com.eventos.dao.impl.BilheteDAOJDBC;
import com.eventos.dao.impl.ClienteDAOJDBC;
import com.eventos.dao.impl.ComprovanteDAOJDBC;
import com.eventos.dao.impl.EventoDAOJDBC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Único ponto do projeto onde o Spring conhece as implementações
 * concretas (*DAOJDBC). Controllers e Commands continuam sem
 * nenhuma dependência de Spring — são POJOs comuns, como na
 * versão console. Isso é o mesmo papel que o composition root
 * do Main.java tinha, só que delegado ao container.
 */
@Configuration
public class AppConfig {

    @Bean
    public EventoDAO eventoDAO() {
        return new EventoDAOJDBC();
    }

    @Bean
    public ClienteDAO clienteDAO() {
        return new ClienteDAOJDBC();
    }

    @Bean
    public BilheteDAO bilheteDAO() {
        return new BilheteDAOJDBC();
    }

    @Bean
    public ComprovanteDAO comprovanteDAO() {
        return new ComprovanteDAOJDBC();
    }

    @Bean
    public CommandInvoker commandInvoker() {
        return new CommandInvoker();
    }

    @Bean
    public EventoController eventoController(EventoDAO eventoDAO) {
        return new EventoController(eventoDAO);
    }

    @Bean
    public ClienteController clienteController(ClienteDAO clienteDAO) {
        return new ClienteController(clienteDAO);
    }

    @Bean
    public BilheteController bilheteController(BilheteDAO bilheteDAO, EventoDAO eventoDAO,
                                                ComprovanteDAO comprovanteDAO, CommandInvoker invoker) {
        return new BilheteController(bilheteDAO, eventoDAO, comprovanteDAO, invoker);
    }
}
