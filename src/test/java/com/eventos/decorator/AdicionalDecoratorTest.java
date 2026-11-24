package com.eventos.decorator;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * Testes unitários do padrão Decorator (funcionalidade: composição de
 * adicionais sobre o ingresso), escritos no padrão AAA (Arrange, Act, Assert).
 * Não acessam banco de dados nem usam framework além de JUnit e AssertJ.
 */
class AdicionalDecoratorTest {

    @Test
    @DisplayName("Cenário positivo: soma o valor e encadeia a descrição de todos os adicionais sobre o ingresso base")
    void deveSomarValorEEncadearDescricaoDosAdicionais() {
        // Arrange
        ItemIngresso ingressoBase = new IngressoBase("Ingresso Base", new BigDecimal("70.00"));

        // Act
        ItemIngresso item = new FotoJogadorDecorator(
                new AutografoDecorator(
                        new JerseyDecorator(ingressoBase)));

        // Assert
        assertThat(item.getValor()).isEqualByComparingTo("339.70"); // 70,00 + 119,90 + 59,90 + 89,90
        assertThat(item.getDescricao())
                .isEqualTo("Ingresso Base + Jersey (à sua escolha) + Autógrafo do Jogador + Foto com Jogador");
    }

    @Test
    @DisplayName("Cenário negativo: lança erro ao tentar decorar um ingresso nulo")
    void deveLancarErroAoDecorarIngressoNulo() {
        // Arrange
        ItemIngresso ingressoNulo = null;

        // Act
        Throwable erro = catchThrowable(() -> new JerseyDecorator(ingressoNulo));

        // Assert
        assertThat(erro)
                .isInstanceOf(NullPointerException.class)
                .hasMessage("item");
    }
}
