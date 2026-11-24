package com.eventos.builder;

import com.eventos.model.Evento;
import com.eventos.model.StatusEvento;

import java.time.LocalDateTime;

/**
 * BUILDER: constrói um Evento passo a passo, validando dados
 * obrigatórios antes de permitir o build() final. Evita um
 * construtor telescópico com 7+ parâmetros em Evento e mantém
 * a montagem do objeto fora do modelo de domínio.
 */
public class EventoBuilder {

    private String nome;
    private String jogo;
    private LocalDateTime dataHora;
    private String local;
    private String endereco;
    private int capacidadeTotal;
    private double precoBase;

    public EventoBuilder nome(String nome) {
        this.nome = nome;
        return this;
    }

    public EventoBuilder jogo(String jogo) {
        this.jogo = jogo;
        return this;
    }

    public EventoBuilder dataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
        return this;
    }

    public EventoBuilder local(String local) {
        this.local = local;
        return this;
    }

    public EventoBuilder endereco(String endereco) {
        this.endereco = endereco;
        return this;
    }

    public EventoBuilder capacidadeTotal(int capacidadeTotal) {
        this.capacidadeTotal = capacidadeTotal;
        return this;
    }

    public EventoBuilder precoBase(double precoBase) {
        this.precoBase = precoBase;
        return this;
    }

    public Evento build() {
        validar();

        Evento evento = new Evento();
        evento.setNome(nome);
        evento.setJogo(jogo);
        evento.setDataHora(dataHora);
        evento.setLocal(local);
        evento.setEndereco(endereco);
        evento.setCapacidadeTotal(capacidadeTotal);
        evento.setCapacidadeDisponivel(capacidadeTotal);
        evento.setPrecoBase(precoBase);
        evento.setStatus(StatusEvento.PLANEJADO);
        return evento;
    }

    private void validar() {
        if (nome == null || nome.isBlank()) {
            throw new IllegalStateException("Evento precisa de um nome.");
        }
        if (jogo == null || jogo.isBlank()) {
            throw new IllegalStateException("Evento precisa informar o jogo/modalidade.");
        }
        if (dataHora == null) {
            throw new IllegalStateException("Evento precisa de data e hora.");
        }
        if (local == null || local.isBlank()) {
            throw new IllegalStateException("Evento precisa de um local.");
        }
        if (capacidadeTotal <= 0) {
            throw new IllegalStateException("Capacidade total deve ser maior que zero.");
        }
        if (precoBase < 0) {
            throw new IllegalStateException("Preço base não pode ser negativo.");
        }
    }
}
