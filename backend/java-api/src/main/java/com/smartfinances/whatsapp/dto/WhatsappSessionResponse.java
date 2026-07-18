package com.smartfinances.whatsapp.dto;

import com.smartfinances.domain.WhatsappSessionState;
import java.time.Instant;

public class WhatsappSessionResponse {

    private String phoneE164;
    private String userId;
    private WhatsappSessionState state;
    private String draft;
    private Instant expiresAt;
    private Instant updatedAt;

    public String getPhoneE164() {
        return phoneE164;
    }

    public void setPhoneE164(String phoneE164) {
        this.phoneE164 = phoneE164;
    }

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

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
