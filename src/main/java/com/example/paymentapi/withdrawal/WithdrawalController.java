package com.example.paymentapi.withdrawal;

import com.example.paymentapi.common.ratelimit.RateLimitService;
import com.example.paymentapi.common.security.SecurityUtils;
import com.example.paymentapi.withdrawal.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/api/v1/withdrawals")
@RequiredArgsConstructor
public class WithdrawalController {
    private final WithdrawalService withdrawalService;
    private final RateLimitService rateLimitService;

    @PostMapping
    public WithdrawalResponse create(@RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey, @Valid @RequestBody WithdrawalRequest request) {
        Long userId = SecurityUtils.currentUser().id();
        rateLimitService.assertAllowed("rate:withdrawal:user:" + userId, 5, Duration.ofMinutes(1));
        return withdrawalService.create(userId, idempotencyKey, request);
    }

    @GetMapping
    public List<WithdrawalResponse> list() {
        return withdrawalService.list(SecurityUtils.currentUser().id());
    }

    @GetMapping("/{id}")
    public WithdrawalResponse detail(@PathVariable Long id) {
        return withdrawalService.detail(SecurityUtils.currentUser().id(), id);
    }
}
