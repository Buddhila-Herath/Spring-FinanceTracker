package com.application.stringapp.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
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
    private String userId;

    @DBRef // Reference to the Category collection
    private Category category;

    private BigDecimal amount;
    private BigDecimal spent = BigDecimal.ZERO;
    private String currency;
    private LocalDate startDate;
    private LocalDate endDate;
}
