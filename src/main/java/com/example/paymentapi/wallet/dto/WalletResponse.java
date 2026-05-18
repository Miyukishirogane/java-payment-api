package com.example.paymentapi.wallet.dto;

import java.math.BigDecimal;

public record WalletResponse(Long walletId, String currency, BigDecimal balance) {}
