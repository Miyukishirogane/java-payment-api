package com.example.paymentapi.transaction;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByFromWalletIdAndIdempotencyKey(Long fromWalletId, String idempotencyKey);

    @Query("""
        SELECT t FROM Transaction t
        WHERE (t.fromWalletId = :walletId OR t.toWalletId = :walletId)
          AND (:cursorCreatedAt IS NULL OR t.createdAt < :cursorCreatedAt OR (t.createdAt = :cursorCreatedAt AND t.id < :cursorId))
        ORDER BY t.createdAt DESC, t.id DESC
    """)
    List<Transaction> findHistory(@Param("walletId") Long walletId, @Param("cursorCreatedAt") OffsetDateTime cursorCreatedAt, @Param("cursorId") Long cursorId, Pageable pageable);

    @Query("SELECT t FROM Transaction t WHERE t.id = :id AND (t.fromWalletId = :walletId OR t.toWalletId = :walletId)")
    Optional<Transaction> findUserTransaction(@Param("id") Long id, @Param("walletId") Long walletId);
}
