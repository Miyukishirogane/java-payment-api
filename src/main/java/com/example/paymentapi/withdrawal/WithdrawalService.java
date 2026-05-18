package com.example.paymentapi.withdrawal;

import com.example.paymentapi.audit.*;
import com.example.paymentapi.common.exception.*;
import com.example.paymentapi.common.util.CodeGenerator;
import com.example.paymentapi.wallet.*;
import com.example.paymentapi.withdrawal.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WithdrawalService {
    private final WithdrawalRepository withdrawalRepository;
    private final WalletRepository walletRepository;
    private final AuditLogRepository auditLogRepository;

    @Transactional
    @CacheEvict(value = "walletProfiles", key = "#userId")
    public WithdrawalResponse create(Long userId, String idempotencyKey, WithdrawalRequest request) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) throw new BadRequestException("IDEMPOTENCY_KEY_REQUIRED", "Idempotency-Key header is required");
        var existing = withdrawalRepository.findByUserIdAndIdempotencyKey(userId, idempotencyKey);
        if (existing.isPresent()) return WithdrawalResponse.from(existing.get());
        Wallet wallet = walletRepository.findByUserIdAndCurrency(userId, "VND").orElseThrow(() -> new NotFoundException("Wallet not found"));
        OffsetDateTime now = OffsetDateTime.now();
        if (walletRepository.debitIfEnoughBalance(wallet.getId(), request.amount(), now) != 1) throw new BadRequestException("INSUFFICIENT_BALANCE", "Insufficient balance");
        Withdrawal withdrawal = withdrawalRepository.save(Withdrawal.builder().withdrawalCode(CodeGenerator.generate("WD")).userId(userId).walletId(wallet.getId()).amount(request.amount()).currency("VND").bankAccount(request.bankAccount()).status(WithdrawalStatus.PENDING).idempotencyKey(idempotencyKey).createdAt(now).updatedAt(now).build());
        return WithdrawalResponse.from(withdrawal);
    }

    public List<WithdrawalResponse> list(Long userId) {
        return withdrawalRepository.findByUserIdOrderByCreatedAtDescIdDesc(userId).stream().map(WithdrawalResponse::from).toList();
    }

    public WithdrawalResponse detail(Long userId, Long id) {
        return withdrawalRepository.findByIdAndUserId(id, userId).map(WithdrawalResponse::from).orElseThrow(() -> new NotFoundException("Withdrawal not found"));
    }

    @Transactional
    public WithdrawalResponse approve(Long adminId, Long id) {
        Withdrawal withdrawal = withdrawalRepository.findById(id).orElseThrow(() -> new NotFoundException("Withdrawal not found"));
        if (withdrawal.getStatus() != WithdrawalStatus.PENDING) throw new BadRequestException("WITHDRAWAL_ALREADY_PROCESSED", "Withdrawal already processed");
        withdrawal.setStatus(WithdrawalStatus.APPROVED);
        withdrawal.setUpdatedAt(OffsetDateTime.now());
        audit(adminId, "APPROVE_WITHDRAWAL", id);
        return WithdrawalResponse.from(withdrawalRepository.save(withdrawal));
    }

    @Transactional
    @CacheEvict(value = "walletProfiles", allEntries = true)
    public WithdrawalResponse reject(Long adminId, Long id, String reason) {
        Withdrawal withdrawal = withdrawalRepository.findById(id).orElseThrow(() -> new NotFoundException("Withdrawal not found"));
        if (withdrawal.getStatus() != WithdrawalStatus.PENDING) throw new BadRequestException("WITHDRAWAL_ALREADY_PROCESSED", "Withdrawal already processed");
        OffsetDateTime now = OffsetDateTime.now();
        walletRepository.credit(withdrawal.getWalletId(), withdrawal.getAmount(), now);
        withdrawal.setStatus(WithdrawalStatus.REJECTED);
        withdrawal.setRejectReason(reason);
        withdrawal.setUpdatedAt(now);
        audit(adminId, "REJECT_WITHDRAWAL", id);
        return WithdrawalResponse.from(withdrawalRepository.save(withdrawal));
    }

    private void audit(Long actorId, String action, Long id) {
        auditLogRepository.save(AuditLog.builder().actorUserId(actorId).action(action).resourceType("WITHDRAWAL").resourceId(id.toString()).createdAt(OffsetDateTime.now()).build());
    }
}
