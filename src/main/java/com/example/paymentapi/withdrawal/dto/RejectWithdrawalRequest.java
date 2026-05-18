package com.example.paymentapi.withdrawal.dto;

import jakarta.validation.constraints.NotBlank;

public record RejectWithdrawalRequest(@NotBlank String reason) {}
