package com.eventos.model;

import java.time.LocalDateTime;

/**
 * Relacionamento 1:1 com Bilhete: cada bilhete emitido gera
 * exatamente um comprovante/QR Code de validação de entrada.
 */
public class Comprovante {

    private Integer idComprovante;
    private String codigoQR;
    private LocalDateTime dataEmissao;
    private boolean validadoNaEntrada;
    private Integer idBilhete;

    public Comprovante() {
    }

    public Comprovante(String codigoQR, LocalDateTime dataEmissao, Integer idBilhete) {
        this.codigoQR = codigoQR;
        this.dataEmissao = dataEmissao;
        this.idBilhete = idBilhete;
        this.validadoNaEntrada = false;
    }

    public Integer getIdComprovante() {
        return idComprovante;
    }

    public void setIdComprovante(Integer idComprovante) {
        this.idComprovante = idComprovante;
    }

    public String getCodigoQR() {
        return codigoQR;
    }

    public void setCodigoQR(String codigoQR) {
        this.codigoQR = codigoQR;
    }

    public LocalDateTime getDataEmissao() {
        return dataEmissao;
    }

    public void setDataEmissao(LocalDateTime dataEmissao) {
        this.dataEmissao = dataEmissao;
    }

    public boolean isValidadoNaEntrada() {
        return validadoNaEntrada;
    }

    public void setValidadoNaEntrada(boolean validadoNaEntrada) {
        this.validadoNaEntrada = validadoNaEntrada;
    }

    public Integer getIdBilhete() {
        return idBilhete;
    }

    public void setIdBilhete(Integer idBilhete) {
        this.idBilhete = idBilhete;
    }

    @Override
    public String toString() {
        return "Comprovante{codigoQR='" + codigoQR + "', idBilhete=" + idBilhete +
                ", validado=" + validadoNaEntrada + '}';
    }
}
