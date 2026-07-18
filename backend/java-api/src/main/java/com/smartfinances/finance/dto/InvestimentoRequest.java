package com.smartfinances.finance.dto;

import com.smartfinances.domain.InvestimentoOperacao;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public class InvestimentoRequest {

    @NotNull
    private InvestimentoOperacao operacao;

    @NotBlank
    private String tipo;

    @NotBlank
    private String ticker;

    private String setor;

    @NotNull
    private LocalDate data;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal quantidade;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal preco;

    private BigDecimal outrosCustos;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal valorTotal;

    private Short score;
    private String criadoPor;

    public InvestimentoOperacao getOperacao() {
        return operacao;
    }

    public void setOperacao(InvestimentoOperacao operacao) {
        this.operacao = operacao;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getTicker() {
        return ticker;
    }

    public void setTicker(String ticker) {
        this.ticker = ticker;
    }

    public String getSetor() {
        return setor;
    }

    public void setSetor(String setor) {
        this.setor = setor;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(BigDecimal quantidade) {
        this.quantidade = quantidade;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public BigDecimal getOutrosCustos() {
        return outrosCustos;
    }

    public void setOutrosCustos(BigDecimal outrosCustos) {
        this.outrosCustos = outrosCustos;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public Short getScore() {
        return score;
    }

    public void setScore(Short score) {
        this.score = score;
    }

    public String getCriadoPor() {
        return criadoPor;
    }

    public void setCriadoPor(String criadoPor) {
        this.criadoPor = criadoPor;
    }
}
