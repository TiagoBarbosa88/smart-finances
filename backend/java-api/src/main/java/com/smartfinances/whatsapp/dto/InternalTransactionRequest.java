package com.smartfinances.whatsapp.dto;

import com.smartfinances.finance.dto.TransactionRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class InternalTransactionRequest {

    @NotBlank
    private String userId;

    @NotNull
    @Valid
    private TransactionRequest transaction;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public TransactionRequest getTransaction() {
        return transaction;
    }

    public void setTransaction(TransactionRequest transaction) {
        this.transaction = transaction;
    }
}
