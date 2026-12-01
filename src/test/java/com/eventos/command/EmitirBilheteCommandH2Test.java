package com.eventos.command;

import com.eventos.builder.EventoBuilder;
import com.eventos.dao.DatabaseInitializer;
import com.eventos.dao.impl.BilheteDAOJDBC;
import com.eventos.dao.impl.ClienteDAOJDBC;
import com.eventos.dao.impl.ComprovanteDAOJDBC;
import com.eventos.dao.impl.EventoDAOJDBC;
import com.eventos.model.Bilhete;
import com.eventos.model.Cliente;
import com.eventos.model.Comprovante;
import com.eventos.model.Evento;
import com.eventos.model.TipoAdicional;
import com.eventos.model.TipoBilhete;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

class EmitirBilheteCommandH2Test {

    private final EventoDAOJDBC eventoDAO = new EventoDAOJDBC();
    private final ClienteDAOJDBC clienteDAO = new ClienteDAOJDBC();
    private final BilheteDAOJDBC bilheteDAO = new BilheteDAOJDBC();
    private final ComprovanteDAOJDBC comprovanteDAO = new ComprovanteDAOJDBC();

    @BeforeEach
    void prepararBancoEmMemoria() throws Exception {

        try (Connection conexao = DriverManager.getConnection(
                System.getProperty("db.url"),
                System.getProperty("db.user"),
                System.getProperty("db.password"));
             Statement comando = conexao.createStatement()) {
            comando.execute("DROP ALL OBJECTS");
        }
        DatabaseInitializer.inicializar();
    }

    @Test
    @DisplayName("Emite e recupera bilhete, adicionais, comprovante e capacidade usando H2")
    void devePersistirEmissaoCompletaNoH2() {

        Evento evento = eventoDAO.inserir(novoEvento(10));
        Cliente cliente = clienteDAO.inserir(novoCliente());
        EmitirBilheteCommand comando = new EmitirBilheteCommand(
                eventoDAO, bilheteDAO, comprovanteDAO,
                evento.getIdEvento(), cliente.getIdCliente(), TipoBilhete.VIP,
                List.of(TipoAdicional.JERSEY, TipoAdicional.FOTO_JOGADOR));

        EmitirBilheteResultado resultado = comando.executar();

        Bilhete salvo = bilheteDAO.consultarPorId(resultado.getBilhete().getIdBilhete()).orElseThrow();
        Comprovante comprovante = comprovanteDAO.consultarPorBilhete(salvo.getIdBilhete()).orElseThrow();
        Evento atualizado = eventoDAO.consultarPorId(evento.getIdEvento()).orElseThrow();

        assertThat(salvo.getTipo()).isEqualTo(TipoBilhete.VIP);
        assertThat(salvo.getPreco()).isEqualTo(335.80);
        assertThat(salvo.getAdicionais()).hasSize(2);
        assertThat(comprovante.getCodigoQR()).startsWith("QR-");
        assertThat(comprovante.getIdBilhete()).isEqualTo(salvo.getIdBilhete());
        assertThat(atualizado.getCapacidadeDisponivel()).isEqualTo(9);
        assertThat(resultado.getValorTotal()).isEqualByComparingTo("335.80");
    }

    @Test
    @DisplayName("Não persiste bilhete quando o evento não tem vagas")
    void naoDevePersistirQuandoEventoEstaLotado() {

        Evento evento = eventoDAO.inserir(novoEvento(0));
        Cliente cliente = clienteDAO.inserir(novoCliente());
        EmitirBilheteCommand comando = new EmitirBilheteCommand(
                eventoDAO, bilheteDAO, comprovanteDAO,
                evento.getIdEvento(), cliente.getIdCliente(), TipoBilhete.PISTA);

        Throwable erro = catchThrowable(comando::executar);

        assertThat(erro).isInstanceOf(IllegalStateException.class)
                .hasMessage("Evento sem ingressos disponíveis: Major CS2");
        assertThat(bilheteDAO.consultarTodos()).isEmpty();
        assertThat(comprovanteDAO.consultarTodos()).isEmpty();
        assertThat(eventoDAO.consultarPorId(evento.getIdEvento()).orElseThrow()
                .getCapacidadeDisponivel()).isZero();
    }

    private Evento novoEvento(int capacidade) {
        Evento evento = new EventoBuilder()
                .nome("Major CS2")
                .jogo("Counter-Strike 2")
                .dataHora(LocalDateTime.now().plusDays(30))
                .local("Arena")
                .capacidadeTotal(10)
                .precoBase(70.00)
                .build();
        evento.setCapacidadeDisponivel(capacidade);
        return evento;
    }

    private Cliente novoCliente() {
        return new Cliente(null, "Ana Silva", "12345678901", "ana@example.com",
                "11999990000", LocalDate.of(2000, 1, 1), "São Paulo");
    }
}
