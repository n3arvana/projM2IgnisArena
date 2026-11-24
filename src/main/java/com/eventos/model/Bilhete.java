package com.eventos.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Produto abstrato do Factory Method (ver BilheteFactory).
 * Cada subtipo (Pista, VIP, Camarote) define seu próprio
 * multiplicador de preço sobre o precoBase do evento.
 */
public abstract class Bilhete {

    protected Integer idBilhete;
    protected String codigo;
    protected TipoBilhete tipo;
    protected int lote;
    protected double preco;
    protected LocalDateTime dataCompra;
    protected StatusBilhete status;
    protected Integer idCliente;
    protected Integer idEvento;
    protected final List<AdicionalBilhete> adicionais = new ArrayList<>();

    protected Bilhete(TipoBilhete tipo) {
        this.tipo = tipo;
    }

    /** Multiplicador aplicado sobre o preço base do evento. */
    public abstract double getMultiplicadorPreco();

    public Integer getIdBilhete() {
        return idBilhete;
    }

    public void setIdBilhete(Integer idBilhete) {
        this.idBilhete = idBilhete;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public TipoBilhete getTipo() {
        return tipo;
    }

    public int getLote() {
        return lote;
    }

    public void setLote(int lote) {
        this.lote = lote;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    public LocalDateTime getDataCompra() {
        return dataCompra;
    }

    public void setDataCompra(LocalDateTime dataCompra) {
        this.dataCompra = dataCompra;
    }

    public StatusBilhete getStatus() {
        return status;
    }

    public void setStatus(StatusBilhete status) {
        this.status = status;
    }

    public Integer getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Integer idCliente) {
        this.idCliente = idCliente;
    }

    public Integer getIdEvento() {
        return idEvento;
    }

    public void setIdEvento(Integer idEvento) {
        this.idEvento = idEvento;
    }

    public List<AdicionalBilhete> getAdicionais() {
        return Collections.unmodifiableList(adicionais);
    }

    public void adicionarAdicional(AdicionalBilhete adicional) {
        adicionais.add(adicional);
    }

    /** Soma do valor de todos os adicionais comprados com este bilhete. */
    public BigDecimal getValorAdicionais() {
        return adicionais.stream()
                .map(AdicionalBilhete::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public String toString() {
        return "Bilhete{" +
                "id=" + idBilhete +
                ", codigo='" + codigo + '\'' +
                ", tipo=" + tipo +
                ", lote=" + lote +
                ", preco=" + preco +
                ", status=" + status +
                ", idCliente=" + idCliente +
                ", idEvento=" + idEvento +
                ", adicionais=" + adicionais +
                '}';
    }
}
