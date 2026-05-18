package com.example.paymentapi.common.response;

import java.time.OffsetDateTime;
import java.util.List;

public record ApiErrorResponse(int statusCode, String code, String message, List<?> details, OffsetDateTime timestamp, String path) {}
