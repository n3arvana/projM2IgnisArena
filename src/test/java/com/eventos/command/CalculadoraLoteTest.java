package com.eventos.command;

import com.eventos.builder.EventoBuilder;
import com.eventos.model.Evento;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * Testes unitários da funcionalidade "Precificação dinâmica por lote"
 * (CalculadoraLote), escritos no padrão AAA (Arrange, Act, Assert):
 * quanto mais ingressos vendidos, mais caro o lote.
 */
class CalculadoraLoteTest {

    private static final int CAPACIDADE_TOTAL = 100;

    @Test
    @DisplayName("Cenário positivo: define o lote pelo percentual vendido e aplica o multiplicador de cada lote")
    void deveDefinirLotePeloPercentualVendidoEAplicarMultiplicador() {
        // Arrange: ingressos vendidos de 100, nos limites de 50% e 80%
        CalculadoraLote calculadora = new CalculadoraLote();
        List<Integer> vendidos = List.of(0, 49, 50, 79, 80, 100);

        // Act
        List<Integer> lotes = vendidos.stream()
                .map(qtd -> calculadora.calcularLote(eventoComVendidos(qtd)))
                .toList();
        List<Double> multiplicadores = lotes.stream()
                .map(calculadora::calcularMultiplicador)
                .toList();

        // Assert
        assertThat(lotes).containsExactly(1, 1, 2, 2, 3, 3);
        assertThat(multiplicadores).containsExactly(1.00, 1.00, 1.15, 1.15, 1.35, 1.35);
    }

    @Test
    @DisplayName("Cenário negativo: recusa um lote que não existe em vez de cobrar o preço mais caro")
    void deveRecusarLoteInexistente() {
        // Arrange
        CalculadoraLote calculadora = new CalculadoraLote();

        // Act
        Throwable erroAbaixo = catchThrowable(() -> calculadora.calcularMultiplicador(0));
        Throwable erroAcima = catchThrowable(() -> calculadora.calcularMultiplicador(4));

        // Assert
        assertThat(erroAbaixo)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Lote inválido: 0");
        assertThat(erroAcima)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Lote inválido: 4");
    }

    private Evento eventoComVendidos(int vendidos) {
        Evento evento = new EventoBuilder()
                .nome("Major CS2")
                .jogo("Counter-Strike 2")
                .dataHora(LocalDateTime.now().plusDays(30))
                .local("Arena")
                .capacidadeTotal(CAPACIDADE_TOTAL)
                .precoBase(70.00)
                .build();
        evento.setCapacidadeDisponivel(CAPACIDADE_TOTAL - vendidos);
        return evento;
    }
}
