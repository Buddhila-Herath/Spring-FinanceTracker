package com.application.stringapp.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Document(collection = "subscriptions") // Marks this as a MongoDB collection
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Subscription {

    @Id
    private String id; // Use String instead of Long for MongoDB IDs

    private String userId; // Store the user's ID
    private String userName; // Store the user's Name
    private String email;
    private String subscriptionType; // e.g., Weekly, Monthly, Yearly

    private String subscriptionName; // e.g., "Premium Plan", "Basic Plan"
    private BigDecimal amount; // Store the price of the subscription

    private LocalDateTime startDate;
    private LocalDateTime expiryDate;
    private boolean isActive;
}

