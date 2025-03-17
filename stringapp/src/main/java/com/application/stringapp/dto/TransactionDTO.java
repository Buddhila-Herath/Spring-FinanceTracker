package com.application.stringapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionDTO {
    private String id;
    // private String userId;
    private String budgetId;
    private String type; // "Income" or "Expense"
    private BigDecimal amount;
    private String categoryName;
    private String description;
    private List<String> tags;
    private LocalDate date;
    private boolean recurring;
}