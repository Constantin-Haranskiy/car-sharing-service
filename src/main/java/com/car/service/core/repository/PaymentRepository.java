package com.car.service.core.repository;

import com.car.service.core.model.Payment;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    @Query("SELECT p FROM Payment p WHERE (:userId IS NULL OR p.rental.user.id = :userId)")
    Page<Payment> findByOptionalUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT p FROM Payment p LEFT JOIN FETCH p.rental r LEFT JOIN FETCH r.user "
            + "WHERE p.sessionId = :sessionId")
    Optional<Payment> findPaymentBySessionId(@Param("sessionId") String sessionId);
}
