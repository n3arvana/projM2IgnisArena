package com.eventos.model;

import java.time.LocalDateTime;

/**
 * Entidade Evento (e-sports presencial).
 * Construída obrigatoriamente via EventoBuilder (padrão Builder).
 */
public class Evento {

    private Integer idEvento;
    private String nome;
    private String jogo;
    private LocalDateTime dataHora;
    private String local;
    private String endereco;
    private int capacidadeTotal;
    private int capacidadeDisponivel;
    private double precoBase;
    private StatusEvento status;

    /**
     * Construtor visível apenas para uso interno do EventoBuilder
     * (única forma suportada de montar um Evento válido). Não é
     * privado por estarem em pacotes diferentes, mas a convenção
     * do projeto é: sempre use EventoBuilder, nunca "new Evento()".
     */
    public Evento() {
    }

    public Integer getIdEvento() {
        return idEvento;
    }

    public void setIdEvento(Integer idEvento) {
        this.idEvento = idEvento;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getJogo() {
        return jogo;
    }

    public void setJogo(String jogo) {
        this.jogo = jogo;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public String getLocal() {
        return local;
    }

    public void setLocal(String local) {
        this.local = local;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public int getCapacidadeTotal() {
        return capacidadeTotal;
    }

    public void setCapacidadeTotal(int capacidadeTotal) {
        this.capacidadeTotal = capacidadeTotal;
    }

    public int getCapacidadeDisponivel() {
        return capacidadeDisponivel;
    }

    public void setCapacidadeDisponivel(int capacidadeDisponivel) {
        this.capacidadeDisponivel = capacidadeDisponivel;
    }

    public double getPrecoBase() {
        return precoBase;
    }

    public void setPrecoBase(double precoBase) {
        this.precoBase = precoBase;
    }

    public StatusEvento getStatus() {
        return status;
    }

    public void setStatus(StatusEvento status) {
        this.status = status;
    }

    /**
     * Percentual de ingressos já vendidos. Usado pela automação
     * de precificação dinâmica (ver EmitirBilheteCommand).
     */
    public double percentualVendido() {
        if (capacidadeTotal == 0) {
            return 0;
        }
        int vendidos = capacidadeTotal - capacidadeDisponivel;
        return (vendidos * 100.0) / capacidadeTotal;
    }

    public boolean temCapacidadeDisponivel() {
        return capacidadeDisponivel > 0;
    }

    public void decrementarCapacidade() {
        if (!temCapacidadeDisponivel()) {
            throw new IllegalStateException("Evento sem capacidade disponível: " + nome);
        }
        capacidadeDisponivel--;
    }

    @Override
    public String toString() {
        return "Evento{" +
                "id=" + idEvento +
                ", nome='" + nome + '\'' +
                ", jogo='" + jogo + '\'' +
                ", dataHora=" + dataHora +
                ", local='" + local + '\'' +
                ", capacidadeDisponivel=" + capacidadeDisponivel + "/" + capacidadeTotal +
                ", precoBase=" + precoBase +
                ", status=" + status +
                '}';
    }
}
