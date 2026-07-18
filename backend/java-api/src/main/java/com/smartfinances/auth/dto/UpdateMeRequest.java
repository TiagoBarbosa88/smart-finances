package com.smartfinances.auth.dto;

import jakarta.validation.constraints.Size;

public class UpdateMeRequest {

    @Size(max = 255)
    private String nome;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}
