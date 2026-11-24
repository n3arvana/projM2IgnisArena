package com.eventos.command;

import com.eventos.builder.EventoBuilder;
import com.eventos.dao.BilheteDAO;
import com.eventos.dao.ComprovanteDAO;
import com.eventos.dao.EventoDAO;
import com.eventos.model.Bilhete;
import com.eventos.model.Evento;
import com.eventos.model.StatusBilhete;
import com.eventos.model.TipoAdicional;
import com.eventos.model.TipoBilhete;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitários da funcionalidade "Emitir bilhete" (EmitirBilheteCommand),
 * que reúne Command, Factory Method, precificação por lote e Decorator.
 *
 * Padrão AAA (Arrange, Act, Assert). Como a funcionalidade acessa o banco de
 * dados através dos DAOs, eles são simulados com Mockito (Opção 3 do material:
 * "Simular os dados com o Mockito"), então os testes não dependem de banco.
 */
@ExtendWith(MockitoExtension.class)
class EmitirBilheteCommandTest {

    private static final Integer ID_EVENTO = 1;
    private static final Integer ID_EVENTO_INEXISTENTE = 99;
    private static final Integer ID_CLIENTE = 1;

    @Mock
    private EventoDAO eventoDAO;

    @Mock
    private BilheteDAO bilheteDAO;

    @Mock
    private ComprovanteDAO comprovanteDAO;

    @Test
    @DisplayName("Cenário positivo: emite bilhete com adicionais, soma o preço, grava, debita a vaga e gera o comprovante")
    void deveEmitirBilheteComAdicionaisDebitarVagaEGerarComprovante() {
        // Arrange
        Evento evento = criarEvento(100, 100);
        when(eventoDAO.consultarPorId(ID_EVENTO)).thenReturn(Optional.of(evento));
        EmitirBilheteCommand comando = criarComando(ID_EVENTO, TipoBilhete.PISTA,
                TipoAdicional.JERSEY, TipoAdicional.FOTO_JOGADOR);

        // Act
        EmitirBilheteResultado resultado = comando.executar();

        // Assert
        ArgumentCaptor<Bilhete> bilheteGravado = ArgumentCaptor.forClass(Bilhete.class);
        verify(bilheteDAO).inserir(bilheteGravado.capture());
        verify(eventoDAO).atualizarCapacidadeDisponivel(ID_EVENTO, 99);
        verify(comprovanteDAO).inserir(resultado.getComprovante());

        assertThat(resultado.getValorTotal()).isEqualByComparingTo("279.80"); // 70,00 + 119,90 + 89,90
        assertThat(resultado.getDescricao())
                .isEqualTo("Ingresso PISTA (lote 1) + Jersey (à sua escolha) + Foto com Jogador");
        assertThat(bilheteGravado.getValue()).isSameAs(resultado.getBilhete());
        assertThat(resultado.getBilhete().getStatus()).isEqualTo(StatusBilhete.PAGO);
        assertThat(resultado.getBilhete().getAdicionais()).hasSize(2);
    }

    @Test
    @DisplayName("Cenário negativo: recusa emitir bilhete para um evento que não existe e não grava nada")
    void deveFalharQuandoEventoNaoExiste() {
        // Arrange
        when(eventoDAO.consultarPorId(ID_EVENTO_INEXISTENTE)).thenReturn(Optional.empty());
        EmitirBilheteCommand comando = criarComando(ID_EVENTO_INEXISTENTE, TipoBilhete.VIP,
                TipoAdicional.JERSEY);

        // Act
        Throwable erro = catchThrowable(comando::executar);

        // Assert (a API traduz esta exceção em HTTP 404: id inexistente)
        assertThat(erro)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Evento não encontrado: 99");
        verify(bilheteDAO, never()).inserir(any());
        verify(comprovanteDAO, never()).inserir(any());
        verify(eventoDAO, never()).atualizarCapacidadeDisponivel(anyInt(), anyInt());
    }

    private Evento criarEvento(int capacidadeTotal, int capacidadeDisponivel) {
        Evento evento = new EventoBuilder()
                .nome("Major CS2")
                .jogo("Counter-Strike 2")
                .dataHora(LocalDateTime.now().plusDays(30))
                .local("Arena")
                .capacidadeTotal(capacidadeTotal)
                .precoBase(70.00)
                .build();
        evento.setIdEvento(ID_EVENTO);
        evento.setCapacidadeDisponivel(capacidadeDisponivel);
        return evento;
    }

    private EmitirBilheteCommand criarComando(Integer idEvento, TipoBilhete tipo, TipoAdicional... adicionais) {
        return new EmitirBilheteCommand(eventoDAO, bilheteDAO, comprovanteDAO,
                idEvento, ID_CLIENTE, tipo, List.of(adicionais));
    }
}
