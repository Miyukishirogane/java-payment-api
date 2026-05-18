package com.example.paymentapi.auth.dto;

public record LoginResponse(String accessToken, String tokenType, long expiresIn) {}
