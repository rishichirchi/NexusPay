package com.github.rishichirchi.account_service.services;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.github.rishichirchi.account_service.dto.TransactionInitiatedEvent;

@Service
public class TransactionConsumer {
    
    private final AccountService accountService;
    
    public TransactionConsumer(AccountService accountService) {
        this.accountService = accountService;
    }

    @KafkaListener(topics = "transaction.requests", groupId = "account-service-group")
    public void consume(TransactionInitiatedEvent event) {
        System.out.println("Received transaction event: " + event);
        
        try {
            accountService.processTransaction(
                event.getFromAccountId(), 
                event.getToAccountId(), 
                event.getAmount()
            );
            System.out.println("Transaction processed successfully");
        } catch (Exception e) {
            System.err.println("Failed to process transaction: " + e.getMessage());
        }
    }
}
