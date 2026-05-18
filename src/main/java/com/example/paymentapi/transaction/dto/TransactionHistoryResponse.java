package com.example.paymentapi.transaction.dto;

import java.util.List;

public record TransactionHistoryResponse(List<TransactionResponse> data, PageMeta meta) {}
