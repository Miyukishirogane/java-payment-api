package com.example.paymentapi.common.util;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public final class CodeGenerator {
    private CodeGenerator() {}
    public static String generate(String prefix) {
        return prefix + OffsetDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
