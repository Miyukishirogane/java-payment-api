package com.example.paymentapi.withdrawal.dto;

import com.example.paymentapi.withdrawal.Withdrawal;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record WithdrawalResponse(Long id, String withdrawalCode, BigDecimal amount, String currency, String bankAccount, String status, String rejectReason, OffsetDateTime createdAt) {
    public static WithdrawalResponse from(Withdrawal w) { return new WithdrawalResponse(w.getId(), w.getWithdrawalCode(), w.getAmount(), w.getCurrency(), w.getBankAccount(), w.getStatus().name(), w.getRejectReason(), w.getCreatedAt()); }
}
