package com.example.paymentapi.wallet;

import com.example.paymentapi.common.security.SecurityUtils;
import com.example.paymentapi.wallet.dto.WalletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/wallets")
@RequiredArgsConstructor
public class WalletController {
    private final WalletService walletService;

    @GetMapping("/me")
    public WalletResponse me() { return walletService.me(SecurityUtils.currentUser().id()); }
}
