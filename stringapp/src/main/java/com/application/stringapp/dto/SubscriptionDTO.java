package com.application.stringapp.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionDTO {
    private String userId;
    
    @NotBlank(message = "Subscription type is required")
    private String subscriptionType;
    
    @NotBlank(message = "Subscription name is required")
    private String subscriptionName;
    
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;
    
    private String currency;
    private LocalDateTime nextBillingDate;
    private String billingCycle;
}