package com.example.paymentapi.transaction.dto;

public record PageMeta(int limit, boolean hasNext, String nextCursor) {}
