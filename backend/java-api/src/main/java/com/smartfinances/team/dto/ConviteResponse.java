package com.smartfinances.team.dto;

import com.smartfinances.domain.AppRole;
import com.smartfinances.domain.ConviteStatus;
import java.time.Instant;

public class ConviteResponse {

    private Long id;
    private String nome;
    private String email;
    private AppRole role;
    private ConviteStatus status;
    private Instant criadoEm;
    private String convidadoPor;
    private String invitedBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public AppRole getRole() {
        return role;
    }

    public void setRole(AppRole role) {
        this.role = role;
    }

    public ConviteStatus getStatus() {
        return status;
    }

    public void setStatus(ConviteStatus status) {
        this.status = status;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(Instant criadoEm) {
        this.criadoEm = criadoEm;
    }

    public String getConvidadoPor() {
        return convidadoPor;
    }

    public void setConvidadoPor(String convidadoPor) {
        this.convidadoPor = convidadoPor;
    }

    public String getInvitedBy() {
        return invitedBy;
    }

    public void setInvitedBy(String invitedBy) {
        this.invitedBy = invitedBy;
    }
}
