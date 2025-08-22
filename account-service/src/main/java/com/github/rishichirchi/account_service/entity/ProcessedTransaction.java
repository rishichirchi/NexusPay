package com.github.rishichirchi.account_service.entity;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ProcessedTransaction {
    @Id
    private String transactionId;
    private Instant processedAt;
}
