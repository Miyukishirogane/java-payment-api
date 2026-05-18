package com.example.paymentapi.transaction.dto;

import com.example.paymentapi.transaction.Transaction;
import java.math.BigDecimal;

public record TransferResponse(String transactionCode, String status, BigDecimal amount, String currency) {
    public static TransferResponse from(Transaction tx) { return new TransferResponse(tx.getTransactionCode(), tx.getStatus().name(), tx.getAmount(), tx.getCurrency()); }
}
