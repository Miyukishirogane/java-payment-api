package com.example.paymentapi.wallet;

import com.example.paymentapi.common.exception.NotFoundException;
import com.example.paymentapi.wallet.dto.WalletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WalletService {
    private final WalletRepository walletRepository;

    @Cacheable(value = "walletProfiles", key = "#userId")
    public WalletResponse me(Long userId) {
        Wallet wallet = walletRepository.findByUserIdAndCurrency(userId, "VND").orElseThrow(() -> new NotFoundException("Wallet not found"));
        return new WalletResponse(wallet.getId(), wallet.getCurrency(), wallet.getBalance());
    }
}
