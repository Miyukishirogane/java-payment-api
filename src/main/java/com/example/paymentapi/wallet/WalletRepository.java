package com.example.paymentapi.wallet;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {
    Optional<Wallet> findByUserIdAndCurrency(Long userId, String currency);

    @Modifying
    @Query("""
        UPDATE Wallet w SET w.balance = w.balance - :amount, w.updatedAt = :now
        WHERE w.id = :walletId AND w.balance >= :amount
    """)
    int debitIfEnoughBalance(@Param("walletId") Long walletId, @Param("amount") BigDecimal amount, @Param("now") OffsetDateTime now);

    @Modifying
    @Query("UPDATE Wallet w SET w.balance = w.balance + :amount, w.updatedAt = :now WHERE w.id = :walletId")
    int credit(@Param("walletId") Long walletId, @Param("amount") BigDecimal amount, @Param("now") OffsetDateTime now);
}
