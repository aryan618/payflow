package com.payment.system.repository;

import com.payment.system.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByTransactionId(String transactionId);
    List<Transaction> findByPaymentPaymentId(String paymentId);
    List<Transaction> findAllByOrderByCreatedAtDesc();
}
