package com.github.rishichirchi.transaction_service.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.github.rishichirchi.transaction_service.dto.TransactionInitiatedEvent;
import com.github.rishichirchi.transaction_service.dto.TransactionRequest;
import com.github.rishichirchi.transaction_service.entities.Transaction;
import com.github.rishichirchi.transaction_service.repository.TransactionRepository;

import jakarta.transaction.Transactional;

@Service
public class TransactionService {
    private static final String TOPIC = "transaction.requests";

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Transactional
    public Transaction initiateTransactions(TransactionRequest request, String idempotencyKey) {
        try {
            String existingTransactionId = redisTemplate.opsForValue().get(idempotencyKey);
            if (existingTransactionId != null) {

                return transactionRepository.findByTransactionId(Long.parseLong(existingTransactionId))
                        .orElseThrow(() -> new RuntimeException("Transaction not found for idempotency key: " + idempotencyKey));
            }

            Transaction transaction = Transaction.builder()
                    .fromAccountId(request.getFromAccountId())
                    .toAccountId(request.getToAccountId())
                    .amount(request.getAmount())
                    .status("PENDING")
                    .build();

            Transaction savedTransaction = transactionRepository.save(transaction);

            redisTemplate.opsForValue().set(idempotencyKey, String.valueOf(savedTransaction.getTransactionId()), 24, TimeUnit.HOURS);

            TransactionInitiatedEvent event = new TransactionInitiatedEvent();
            event.setFromAccountId(savedTransaction.getFromAccountId());
            event.setToAccountId(savedTransaction.getToAccountId());
            event.setAmount(savedTransaction.getAmount());
            event.setTransactionId(savedTransaction.getTransactionId());

            kafkaTemplate.send(TOPIC, event);

            return savedTransaction;

        } catch (Exception e) {
            throw new RuntimeException("Failed to initiate transaction: " + e.getMessage(), e);
        }
    }

}
