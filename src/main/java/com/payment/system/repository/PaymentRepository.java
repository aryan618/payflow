package com.payment.system.repository;

import com.payment.system.model.Payment;
import com.payment.system.model.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByPaymentId(String paymentId);

    List<Payment> findByCustomerId(Long customerId);

    List<Payment> findByStatus(PaymentStatus status);

    List<Payment> findTop10ByOrderByCreatedAtDesc();

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status = 'COMPLETED'")
    BigDecimal getTotalRevenue();

    long countByStatus(PaymentStatus status);

    @Query("SELECT COALESCE(SUM(p.refundedAmount), 0) FROM Payment p")
    BigDecimal getTotalRefunded();

    @Query("SELECT FUNCTION('DATE', p.createdAt) as date, SUM(p.amount) as total " +
           "FROM Payment p WHERE p.status = 'COMPLETED' AND p.createdAt >= :since " +
           "GROUP BY FUNCTION('DATE', p.createdAt) ORDER BY date")
    List<Object[]> getRevenueByDay(@Param("since") LocalDateTime since);

    @Query("SELECT p.paymentMethod, COUNT(p) FROM Payment p GROUP BY p.paymentMethod")
    List<Object[]> countByPaymentMethod();
}
