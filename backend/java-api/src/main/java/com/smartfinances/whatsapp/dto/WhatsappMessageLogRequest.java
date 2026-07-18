package com.smartfinances.whatsapp.dto;

import com.smartfinances.domain.MessageDirection;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class WhatsappMessageLogRequest {

    @NotBlank
    private String phoneE164;

    @NotNull
    private MessageDirection direction;

    @NotBlank
    private String body;

    public String getPhoneE164() {
        return phoneE164;
    }

    public void setPhoneE164(String phoneE164) {
        this.phoneE164 = phoneE164;
    }

    public MessageDirection getDirection() {
        return direction;
    }

    public void setDirection(MessageDirection direction) {
        this.direction = direction;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }
}
