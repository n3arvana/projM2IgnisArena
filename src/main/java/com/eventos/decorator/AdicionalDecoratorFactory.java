package com.eventos.decorator;

import com.eventos.model.OpcaoAdicional;
import com.eventos.model.TipoAdicional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * FACTORY METHOD para os decorators: transforma um TipoAdicional (que chega
 * da API/banco) no Decorator concreto correspondente, evitando que o resto
 * do sistema faça "new JerseyDecorator(...)" e conheça as classes concretas.
 */
public final class AdicionalDecoratorFactory {

    private AdicionalDecoratorFactory() {
    }

    public static AdicionalDecorator criar(TipoAdicional tipo, ItemIngresso item) {
        return switch (tipo) {
            case JERSEY -> new JerseyDecorator(item);
            case AUTOGRAFO -> new AutografoDecorator(item);
            case FOTO_JOGADOR -> new FotoJogadorDecorator(item);
        };
    }

    /** Catálogo de adicionais disponíveis, com descrição e preço de cada um. */
    public static List<OpcaoAdicional> catalogo() {
        ItemIngresso semValor = new IngressoBase("", BigDecimal.ZERO);
        return Arrays.stream(TipoAdicional.values())
                .map(tipo -> criar(tipo, semValor))
                .map(decorator -> new OpcaoAdicional(
                        decorator.getTipo(),
                        decorator.getDescricaoAdicional(),
                        decorator.getValorAdicional()))
                .toList();
    }
}
