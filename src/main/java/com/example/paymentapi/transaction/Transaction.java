package com.example.paymentapi.transaction;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "transactions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Transaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "transaction_code", nullable = false, unique = true)
    private String transactionCode;
    @Column(name = "from_wallet_id")
    private Long fromWalletId;
    @Column(name = "to_wallet_id")
    private Long toWalletId;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private TransactionType type;
    @Column(nullable = false, precision = 36, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false)
    private String currency;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private TransactionStatus status;
    @Column(name = "idempotency_key")
    private String idempotencyKey;
    private String description;
    @Column(name = "created_at")
    private OffsetDateTime createdAt;
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;
}
