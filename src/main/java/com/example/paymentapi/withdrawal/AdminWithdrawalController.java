package com.example.paymentapi.withdrawal;

import com.example.paymentapi.common.security.SecurityUtils;
import com.example.paymentapi.withdrawal.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/withdrawals")
@RequiredArgsConstructor
public class AdminWithdrawalController {
    private final WithdrawalService withdrawalService;

    @PostMapping("/{id}/approve")
    public WithdrawalResponse approve(@PathVariable Long id) { return withdrawalService.approve(SecurityUtils.currentUser().id(), id); }

    @PostMapping("/{id}/reject")
    public WithdrawalResponse reject(@PathVariable Long id, @Valid @RequestBody RejectWithdrawalRequest request) {
        return withdrawalService.reject(SecurityUtils.currentUser().id(), id, request.reason());
    }
}
