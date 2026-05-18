package com.example.paymentapi.transaction;

import com.example.paymentapi.common.ratelimit.RateLimitService;
import com.example.paymentapi.common.security.SecurityUtils;
import com.example.paymentapi.transaction.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
public class TransferController {
    private final TransactionService transactionService;
    private final RateLimitService rateLimitService;

    @PostMapping
    public TransferResponse transfer(@RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey, @Valid @RequestBody TransferRequest request) {
        Long userId = SecurityUtils.currentUser().id();
        rateLimitService.assertAllowed("rate:transfer:user:" + userId, 10, Duration.ofMinutes(1));
        return transactionService.transfer(userId, idempotencyKey, request);
    }
}
