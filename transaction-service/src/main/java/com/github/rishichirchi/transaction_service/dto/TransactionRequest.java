package com.github.rishichirchi.transaction_service.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransactionRequest {
    private String fromAccountId;
    private String toAccountId;
    private BigDecimal amount;
    private String description;
    private String transactionType;
}
