package com.application.stringapp.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "budgets")
public class Budget {

    @Id
    private String id;
    private String userId; // Reference to the user
    private String category; // Category-specific budget
    private BigDecimal amount; // Budget amount
    private BigDecimal spent = BigDecimal.ZERO; // Track spending
    private String currency; // Currency support
    private LocalDate startDate; // Budget start date
    private LocalDate endDate; // Budget end date (optional)
}
