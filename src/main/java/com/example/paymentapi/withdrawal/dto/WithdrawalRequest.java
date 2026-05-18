package com.example.paymentapi.withdrawal.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record WithdrawalRequest(@NotNull @DecimalMin(value = "0.01") BigDecimal amount, @NotBlank String bankAccount) {}
