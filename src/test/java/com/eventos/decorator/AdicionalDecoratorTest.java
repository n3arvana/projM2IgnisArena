package com.eventos.decorator;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

class AdicionalDecoratorTest {

    @Test
    @DisplayName("Cenário positivo: soma o valor e encadeia a descrição de todos os adicionais sobre o ingresso base")
    void deveSomarValorEEncadearDescricaoDosAdicionais() {

        ItemIngresso ingressoBase = new IngressoBase("Ingresso Base", new BigDecimal("70.00"));

        ItemIngresso item = new FotoJogadorDecorator(
                new AutografoDecorator(
                        new JerseyDecorator(ingressoBase)));

        assertThat(item.getValor()).isEqualByComparingTo("339.70");
        assertThat(item.getDescricao())
                .isEqualTo("Ingresso Base + Jersey (à sua escolha) + Autógrafo do Jogador + Foto com Jogador");
    }

    @Test
    @DisplayName("Cenário negativo: lança erro ao tentar decorar um ingresso nulo")
    void deveLancarErroAoDecorarIngressoNulo() {

        ItemIngresso ingressoNulo = null;

        Throwable erro = catchThrowable(() -> new JerseyDecorator(ingressoNulo));

        assertThat(erro)
                .isInstanceOf(NullPointerException.class)
                .hasMessage("item");
    }
}
