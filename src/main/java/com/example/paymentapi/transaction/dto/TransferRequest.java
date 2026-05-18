package com.example.paymentapi.transaction.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record TransferRequest(@NotNull Long toUserId, @NotNull @DecimalMin(value = "0.01") BigDecimal amount, String description) {}
