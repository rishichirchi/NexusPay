package com.github.rishichirchi.transaction_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.github.rishichirchi.transaction_service.entities.Transaction;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    /**
     * Find transaction by transaction ID
     * @param transactionId the transaction ID
     * @return Optional containing the transaction if found
     */
    Optional<Transaction> findByTransactionId(Long transactionId);
}
