package com.eventos.command;

import com.eventos.dao.BilheteDAO;
import com.eventos.dao.ComprovanteDAO;
import com.eventos.dao.EventoDAO;
import com.eventos.decorator.AdicionalDecorator;
import com.eventos.decorator.AdicionalDecoratorFactory;
import com.eventos.decorator.IngressoBase;
import com.eventos.decorator.ItemIngresso;
import com.eventos.factory.BilheteFactory;
import com.eventos.model.AdicionalBilhete;
import com.eventos.model.Bilhete;
import com.eventos.model.Comprovante;
import com.eventos.model.Evento;
import com.eventos.model.StatusBilhete;
import com.eventos.model.TipoAdicional;
import com.eventos.model.TipoBilhete;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

/**
 * COMMAND: encapsula a funcionalidade que automatiza um processo de
 * negócio — emissão de bilhete com cálculo de preço dinâmico por lote,
 * criação do comprovante (1:1) e atualização de capacidade do evento (1:n).
 *
 * Com o M2, a emissão também aceita adicionais (Jersey, Autógrafo, Foto):
 * cada um é aplicado como um DECORATOR sobre o ingresso, e o valor final
 * vem do item decorado (ver pacote com.eventos.decorator).
 */
public class EmitirBilheteCommand implements Command<EmitirBilheteResultado> {

    private final EventoDAO eventoDAO;
    private final BilheteDAO bilheteDAO;
    private final ComprovanteDAO comprovanteDAO;
    private final CalculadoraLote calculadoraLote;

    private final Integer idEvento;
    private final Integer idCliente;
    private final TipoBilhete tipoBilhete;
    private final Set<TipoAdicional> adicionais;

    public EmitirBilheteCommand(EventoDAO eventoDAO, BilheteDAO bilheteDAO,
                                 ComprovanteDAO comprovanteDAO, Integer idEvento,
                                 Integer idCliente, TipoBilhete tipoBilhete) {
        this(eventoDAO, bilheteDAO, comprovanteDAO, idEvento, idCliente, tipoBilhete, null);
    }

    public EmitirBilheteCommand(EventoDAO eventoDAO, BilheteDAO bilheteDAO,
                                 ComprovanteDAO comprovanteDAO, Integer idEvento,
                                 Integer idCliente, TipoBilhete tipoBilhete,
                                 Collection<TipoAdicional> adicionais) {
        this.eventoDAO = eventoDAO;
        this.bilheteDAO = bilheteDAO;
        this.comprovanteDAO = comprovanteDAO;
        this.calculadoraLote = new CalculadoraLote();
        this.idEvento = idEvento;
        this.idCliente = idCliente;
        this.tipoBilhete = tipoBilhete;
        this.adicionais = semRepeticao(adicionais);
    }

    @Override
    public EmitirBilheteResultado executar() {
        Evento evento = buscarEventoDisponivel();

        Bilhete bilhete = montarBilhete(evento);
        ItemIngresso item = decorarComAdicionais(bilhete);
        bilheteDAO.inserir(bilhete);

        evento.decrementarCapacidade();
        eventoDAO.atualizarCapacidadeDisponivel(evento.getIdEvento(), evento.getCapacidadeDisponivel());

        Comprovante comprovante = emitirComprovante(bilhete);
        comprovanteDAO.inserir(comprovante);

        return new EmitirBilheteResultado(bilhete, comprovante, item.getDescricao(), item.getValor());
    }

    private Evento buscarEventoDisponivel() {
        Evento evento = eventoDAO.consultarPorId(idEvento)
                .orElseThrow(() -> new IllegalArgumentException("Evento não encontrado: " + idEvento));
        if (!evento.temCapacidadeDisponivel()) {
            throw new IllegalStateException("Evento sem ingressos disponíveis: " + evento.getNome());
        }
        return evento;
    }

    private Bilhete montarBilhete(Evento evento) {
        int lote = calculadoraLote.calcularLote(evento);
        double multiplicadorLote = calculadoraLote.calcularMultiplicador(lote);

        Bilhete bilhete = BilheteFactory.criarBilhete(tipoBilhete);
        bilhete.setLote(lote);
        bilhete.setPreco(evento.getPrecoBase() * bilhete.getMultiplicadorPreco() * multiplicadorLote);
        bilhete.setDataCompra(LocalDateTime.now());
        bilhete.setStatus(StatusBilhete.PAGO);
        bilhete.setIdCliente(idCliente);
        bilhete.setIdEvento(evento.getIdEvento());
        return bilhete;
    }

    /**
     * Ponto onde o padrão Decorator entra em ação: parte do ingresso base
     * (com o preço do lote) e embrulha, um por vez, cada adicional escolhido.
     * O valor final do bilhete passa a ser o valor do item decorado.
     */
    private ItemIngresso decorarComAdicionais(Bilhete bilhete) {
        ItemIngresso item = new IngressoBase(descreverIngresso(bilhete), BigDecimal.valueOf(bilhete.getPreco()));
        for (TipoAdicional tipo : adicionais) {
            AdicionalDecorator decorator = AdicionalDecoratorFactory.criar(tipo, item);
            bilhete.adicionarAdicional(new AdicionalBilhete(tipo, decorator.getValorAdicional()));
            item = decorator;
        }
        bilhete.setPreco(item.getValor().doubleValue());
        return item;
    }

    private String descreverIngresso(Bilhete bilhete) {
        return "Ingresso " + bilhete.getTipo() + " (lote " + bilhete.getLote() + ")";
    }

    private Comprovante emitirComprovante(Bilhete bilhete) {
        String codigoQR = "QR-" + UUID.randomUUID();
        return new Comprovante(codigoQR, LocalDateTime.now(), bilhete.getIdBilhete());
    }

    /** Remove repetições (o mesmo adicional não pode ser comprado duas vezes no mesmo bilhete). */
    private static Set<TipoAdicional> semRepeticao(Collection<TipoAdicional> origem) {
        Set<TipoAdicional> conjunto = EnumSet.noneOf(TipoAdicional.class);
        if (origem != null) {
            conjunto.addAll(origem);
        }
        return conjunto;
    }
}
