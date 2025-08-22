package com.github.rishichirchi.account_service.repositories;
import com.github.rishichirchi.account_service.entity.ProcessedTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedTransactionRepository extends JpaRepository<ProcessedTransaction, String> {
    
}
