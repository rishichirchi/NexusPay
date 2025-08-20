package com.github.rishichirchi.transaction_service.controllers;

import com.github.rishichirchi.transaction_service.dto.TransactionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class TransactionController {
    
    private static final Logger logger = LoggerFactory.getLogger(TransactionController.class);
    
    @PostMapping("/transactions")
    public ResponseEntity<String> createTransaction(@RequestBody TransactionRequest transactionRequest) {
        logger.info("Received transaction request: {}", transactionRequest);
        
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("Transaction request received and will be processed");
    }
}
