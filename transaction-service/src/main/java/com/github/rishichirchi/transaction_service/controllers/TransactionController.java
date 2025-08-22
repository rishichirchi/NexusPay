package com.github.rishichirchi.transaction_service.controllers;

import com.github.rishichirchi.transaction_service.dto.TransactionRequest;
import com.github.rishichirchi.transaction_service.entities.Transaction;
import com.github.rishichirchi.transaction_service.service.TransactionService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class TransactionController {

    private final TransactionService transactionService;

    private static final Logger logger = LoggerFactory.getLogger(TransactionController.class);

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/transactions")
    public ResponseEntity<Transaction> createTransaction(@RequestHeader("Idempotency-Key") String idempotencyKey, @RequestBody TransactionRequest transactionRequest) {
        logger.info("Received transaction request: {}", transactionRequest);


        Transaction transaction = transactionService.initiateTransactions(transactionRequest, idempotencyKey);

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(transaction);
    }
}
