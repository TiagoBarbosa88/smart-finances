package com.smartfinances.whatsapp.dto;

import com.smartfinances.domain.MessageDirection;
import com.smartfinances.domain.WhatsappSessionState;
import com.smartfinances.finance.dto.TransactionRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public class WhatsappSessionRequest {

    private String userId;

    @NotNull
    private WhatsappSessionState state;

    private String draft;

    @NotNull
    private Instant expiresAt;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public WhatsappSessionState getState() {
        return state;
    }

    public void setState(WhatsappSessionState state) {
        this.state = state;
    }

    public String getDraft() {
        return draft;
    }

    public void setDraft(String draft) {
        this.draft = draft;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }
}
