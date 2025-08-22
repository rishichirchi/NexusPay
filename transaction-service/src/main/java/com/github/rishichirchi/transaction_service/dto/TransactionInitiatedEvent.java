package com.github.rishichirchi.transaction_service.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class TransactionInitiatedEvent {
    private String fromAccountId;
    private String toAccountId;
    private BigDecimal amount;
    private Long transactionId;

}
