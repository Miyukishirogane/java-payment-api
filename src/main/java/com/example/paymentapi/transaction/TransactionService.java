package com.example.paymentapi.transaction;

import com.example.paymentapi.common.exception.BadRequestException;
import com.example.paymentapi.common.exception.NotFoundException;
import com.example.paymentapi.common.util.CodeGenerator;
import com.example.paymentapi.transaction.dto.*;
import com.example.paymentapi.user.UserRepository;
import com.example.paymentapi.wallet.*;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private final WalletRepository walletRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    @CacheEvict(value = "walletProfiles", allEntries = true)
    public TransferResponse transfer(Long currentUserId, String idempotencyKey, TransferRequest request) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) throw new BadRequestException("IDEMPOTENCY_KEY_REQUIRED", "Idempotency-Key header is required");
        if (currentUserId.equals(request.toUserId())) throw new BadRequestException("Cannot transfer to yourself");
        if (!userRepository.existsById(request.toUserId())) throw new NotFoundException("Receiver not found");
        Wallet fromWallet = walletRepository.findByUserIdAndCurrency(currentUserId, "VND").orElseThrow(() -> new NotFoundException("Sender wallet not found"));
        Wallet toWallet = walletRepository.findByUserIdAndCurrency(request.toUserId(), "VND").orElseThrow(() -> new NotFoundException("Receiver wallet not found"));
        var existing = transactionRepository.findByFromWalletIdAndIdempotencyKey(fromWallet.getId(), idempotencyKey);
        if (existing.isPresent()) return TransferResponse.from(existing.get());
        OffsetDateTime now = OffsetDateTime.now();
        if (walletRepository.debitIfEnoughBalance(fromWallet.getId(), request.amount(), now) != 1) throw new BadRequestException("INSUFFICIENT_BALANCE", "Insufficient balance");
        if (walletRepository.credit(toWallet.getId(), request.amount(), now) != 1) throw new BadRequestException("Cannot credit receiver wallet");
        Transaction out = transactionRepository.save(Transaction.builder().transactionCode(CodeGenerator.generate("TX")).fromWalletId(fromWallet.getId()).toWalletId(toWallet.getId()).type(TransactionType.TRANSFER_OUT).amount(request.amount()).currency("VND").status(TransactionStatus.SUCCESS).idempotencyKey(idempotencyKey).description(request.description()).createdAt(now).updatedAt(now).build());
        transactionRepository.save(Transaction.builder().transactionCode(CodeGenerator.generate("TX")).fromWalletId(fromWallet.getId()).toWalletId(toWallet.getId()).type(TransactionType.TRANSFER_IN).amount(request.amount()).currency("VND").status(TransactionStatus.SUCCESS).description(request.description()).createdAt(now).updatedAt(now).build());
        return TransferResponse.from(out);
    }

    public TransactionHistoryResponse history(Long userId, int limit, String cursor) {
        Wallet wallet = walletRepository.findByUserIdAndCurrency(userId, "VND").orElseThrow(() -> new NotFoundException("Wallet not found"));
        Cursor c = Cursor.parse(cursor);
        int safeLimit = Math.min(Math.max(limit, 1), 100);
        var rows = transactionRepository.findHistory(wallet.getId(), c.createdAt, c.id, PageRequest.of(0, safeLimit + 1));
        boolean hasNext = rows.size() > safeLimit;
        if (hasNext) rows = rows.subList(0, safeLimit);
        String next = null;
        if (hasNext && !rows.isEmpty()) {
            Transaction last = rows.get(rows.size() - 1);
            next = Cursor.encode(last.getCreatedAt(), last.getId());
        }
        return new TransactionHistoryResponse(rows.stream().map(TransactionResponse::from).toList(), new PageMeta(safeLimit, hasNext, next));
    }

    @Cacheable(value = "transactionStatus", key = "#userId + ':' + #id")
    public TransactionResponse detail(Long userId, Long id) {
        Wallet wallet = walletRepository.findByUserIdAndCurrency(userId, "VND").orElseThrow(() -> new NotFoundException("Wallet not found"));
        return transactionRepository.findUserTransaction(id, wallet.getId()).map(TransactionResponse::from).orElseThrow(() -> new NotFoundException("Transaction not found"));
    }

    private record Cursor(OffsetDateTime createdAt, Long id) {
        static Cursor parse(String cursor) {
            if (cursor == null || cursor.isBlank()) return new Cursor(null, null);
            String[] parts = new String(Base64.getUrlDecoder().decode(cursor), StandardCharsets.UTF_8).split("\\|", 2);
            return new Cursor(OffsetDateTime.parse(parts[0]), Long.valueOf(parts[1]));
        }
        static String encode(OffsetDateTime createdAt, Long id) {
            return Base64.getUrlEncoder().withoutPadding().encodeToString((createdAt + "|" + id).getBytes(StandardCharsets.UTF_8));
        }
    }
}
