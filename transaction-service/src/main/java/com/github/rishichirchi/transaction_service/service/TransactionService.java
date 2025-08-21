package com.github.rishichirchi.transaction_service.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.github.rishichirchi.transaction_service.dto.TransactionInitiatedEvent;
import com.github.rishichirchi.transaction_service.dto.TransactionRequest;
import com.github.rishichirchi.transaction_service.entities.Transaction;
import com.github.rishichirchi.transaction_service.repository.TransactionRepository;

@Service
public class TransactionService {
    private static final String TOPIC = "transaction.requests";

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private KafkaTemplate<String, TransactionInitiatedEvent> kafkaTemplate;

    public void initiateTransactions(TransactionRequest request) {
      
        Transaction transaction = Transaction.builder()
                .fromAccountId(request.getFromAccountId())
                .toAccountId(request.getToAccountId())
                .amount(request.getAmount())
                .status("PENDING")
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);

        TransactionInitiatedEvent event = new TransactionInitiatedEvent();
        event.setFromAccountId(savedTransaction.getFromAccountId());
        event.setToAccountId(savedTransaction.getToAccountId());
        event.setAmount(savedTransaction.getAmount());

        kafkaTemplate.send(TOPIC, event);
    }

}
