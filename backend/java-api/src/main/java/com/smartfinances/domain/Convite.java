package com.smartfinances.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "convites")
public class Convite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String nome;

    @Column(nullable = false)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppRole role = AppRole.leitor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ConviteStatus status = ConviteStatus.pendente;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    @Column(name = "convidado_por", nullable = false)
    private String convidadoPor;

    @Column(name = "invited_by", length = 36)
    private String invitedBy;

    @PrePersist
    void onCreate() {
        criadoEm = Instant.now();
    }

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
