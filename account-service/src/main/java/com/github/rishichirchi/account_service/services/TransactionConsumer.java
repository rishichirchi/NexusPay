package com.github.rishichirchi.account_service.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.github.rishichirchi.account_service.dto.TransactionInitiatedEvent;

@Service
public class TransactionConsumer {

    private static final Logger logger = LoggerFactory.getLogger(TransactionConsumer.class);
    private final AccountService accountService;

    public TransactionConsumer(AccountService accountService) {
        this.accountService = accountService;
    }

    @KafkaListener(topics = "transaction.requests", groupId = "account-service-group")
    public void consume(TransactionInitiatedEvent event) {
        try {
            logger.info("Processing transaction event: transactionId={}", event.getTransactionId());

            accountService.processTransaction(
                    event.getTransactionId(),
                    event.getFromAccountId(),
                    event.getToAccountId(),
                    event.getAmount());

            logger.info("Transaction processed successfully: transactionId={}", event.getTransactionId());

        } catch (DataIntegrityViolationException e) {
            logger.warn("Duplicate transaction detected, skipping: transactionId={}", event.getTransactionId());
        }

    }
}