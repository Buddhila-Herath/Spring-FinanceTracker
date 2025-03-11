package com.application.stringapp.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data

@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "transactions")
public class Transaction {
    
    @Id
    private String id;

    private String userId;  // Reference to User

    private String budgetId;  // Reference to Budget

    private String type; // "Income" or "Expense"

    private BigDecimal amount;

    private String categoryId; // Reference to Category

    private String description;

    private List<String> tags; // Custom Labels (e.g., #vacation, #work)

    private LocalDate date;

    private boolean recurring; // If the transaction repeats
}