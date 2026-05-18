package com.example.paymentapi.withdrawal;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WithdrawalRepository extends JpaRepository<Withdrawal, Long> {
    Optional<Withdrawal> findByUserIdAndIdempotencyKey(Long userId, String idempotencyKey);
    List<Withdrawal> findByUserIdOrderByCreatedAtDescIdDesc(Long userId);
    Optional<Withdrawal> findByIdAndUserId(Long id, Long userId);
}
