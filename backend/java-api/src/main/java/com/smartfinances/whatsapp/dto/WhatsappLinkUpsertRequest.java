package com.smartfinances.whatsapp.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

public class WhatsappLinkUpsertRequest {

    @NotBlank
    private String userId;

    @NotBlank
    private String workspaceId;

    private String phoneE164;
    private String linkCode;
    private Instant linkCodeExpiresAt;
    private Instant verifiedAt;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getWorkspaceId() {
        return workspaceId;
    }

    public void setWorkspaceId(String workspaceId) {
        this.workspaceId = workspaceId;
    }

    public String getPhoneE164() {
        return phoneE164;
    }

    public void setPhoneE164(String phoneE164) {
        this.phoneE164 = phoneE164;
    }

    public String getLinkCode() {
        return linkCode;
    }

    public void setLinkCode(String linkCode) {
        this.linkCode = linkCode;
    }

    public Instant getLinkCodeExpiresAt() {
        return linkCodeExpiresAt;
    }

    public void setLinkCodeExpiresAt(Instant linkCodeExpiresAt) {
        this.linkCodeExpiresAt = linkCodeExpiresAt;
    }

    public Instant getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(Instant verifiedAt) {
        this.verifiedAt = verifiedAt;
    }
}
