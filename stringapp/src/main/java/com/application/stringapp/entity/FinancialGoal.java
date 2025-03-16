package com.application.stringapp.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entity representing a financial goal for a user.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "financial_goals")
public class FinancialGoal {
    @Id
    private String id;
    private String userId; // Reference to the user
    private String goal; // Goal name (e.g., "Save for a car")
    private BigDecimal targetAmount; // Amount to save
    private BigDecimal savedAmount = BigDecimal.ZERO; // Current saved amount
    private LocalDate targetDate; // Deadline for the goal
    private boolean achieved = false; // Track if the goal is reached
}