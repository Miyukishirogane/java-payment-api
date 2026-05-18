package com.example.paymentapi.transaction;

import com.example.paymentapi.common.security.SecurityUtils;
import com.example.paymentapi.transaction.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {
    private final TransactionService transactionService;

    @GetMapping
    public TransactionHistoryResponse history(@RequestParam(defaultValue = "20") int limit, @RequestParam(required = false) String cursor) {
        return transactionService.history(SecurityUtils.currentUser().id(), limit, cursor);
    }

    @GetMapping("/{id}")
    public TransactionResponse detail(@PathVariable Long id) { return transactionService.detail(SecurityUtils.currentUser().id(), id); }
}
