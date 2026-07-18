package com.smartfinances.finance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class AtivoRequest {

    @NotBlank
    private String ticker;

    @NotBlank
    private String tipo;

    private String setor;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal qtd;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal precoMedio;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal precoAtual;

    private BigDecimal rentabilidadePct;
    private Short score;

    public String getTicker() {
        return ticker;
    }

    public void setTicker(String ticker) {
        this.ticker = ticker;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getSetor() {
        return setor;
    }

    public void setSetor(String setor) {
        this.setor = setor;
    }

    public BigDecimal getQtd() {
        return qtd;
    }

    public void setQtd(BigDecimal qtd) {
        this.qtd = qtd;
    }

    public BigDecimal getPrecoMedio() {
        return precoMedio;
    }

    public void setPrecoMedio(BigDecimal precoMedio) {
        this.precoMedio = precoMedio;
    }

    public BigDecimal getPrecoAtual() {
        return precoAtual;
    }

    public void setPrecoAtual(BigDecimal precoAtual) {
        this.precoAtual = precoAtual;
    }

    public BigDecimal getRentabilidadePct() {
        return rentabilidadePct;
    }

    public void setRentabilidadePct(BigDecimal rentabilidadePct) {
        this.rentabilidadePct = rentabilidadePct;
    }

    public Short getScore() {
        return score;
    }

    public void setScore(Short score) {
        this.score = score;
    }
}
