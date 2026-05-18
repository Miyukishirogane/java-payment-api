package com.example.paymentapi.transaction.dto;

import com.example.paymentapi.transaction.Transaction;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record TransactionResponse(Long id, String transactionCode, String type, BigDecimal amount, String status, OffsetDateTime createdAt) {
    public static TransactionResponse from(Transaction tx) { return new TransactionResponse(tx.getId(), tx.getTransactionCode(), tx.getType().name(), tx.getAmount(), tx.getStatus().name(), tx.getCreatedAt()); }
}
