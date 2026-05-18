package com.example.paymentapi.withdrawal;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "withdrawals")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Withdrawal {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "withdrawal_code", nullable = false, unique = true)
    private String withdrawalCode;
    @Column(name = "user_id", nullable = false)
    private Long userId;
    @Column(name = "wallet_id", nullable = false)
    private Long walletId;
    @Column(nullable = false, precision = 36, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false)
    private String currency;
    @Column(name = "bank_account", nullable = false)
    private String bankAccount;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private WithdrawalStatus status;
    @Column(name = "idempotency_key")
    private String idempotencyKey;
    @Column(name = "reject_reason")
    private String rejectReason;
    @Column(name = "created_at")
    private OffsetDateTime createdAt;
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;
}
