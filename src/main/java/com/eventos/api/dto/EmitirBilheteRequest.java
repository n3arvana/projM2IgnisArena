package com.eventos.api.dto;

import java.util.List;

public class EmitirBilheteRequest {

    private Integer idEvento;
    private Integer idCliente;
    private String tipo; // PISTA, VIP ou CAMAROTE
    private List<String> adicionais; // opcional: JERSEY, AUTOGRAFO, FOTO_JOGADOR

    public Integer getIdEvento() {
        return idEvento;
    }

    public void setIdEvento(Integer idEvento) {
        this.idEvento = idEvento;
    }

    public Integer getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Integer idCliente) {
        this.idCliente = idCliente;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public List<String> getAdicionais() {
        return adicionais;
    }

    public void setAdicionais(List<String> adicionais) {
        this.adicionais = adicionais;
    }
}
