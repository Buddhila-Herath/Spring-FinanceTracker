package com.application.stringapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CurrencyConversionRequestDTO {
    private String fromCurrency; // Example: "USD"
    private String toCurrency;   // Example: "EUR"
    private BigDecimal amount;   // Example: 100
}
