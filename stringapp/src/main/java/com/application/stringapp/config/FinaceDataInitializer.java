package com.application.stringapp.config;

import com.application.stringapp.entity.FinancialGoal;
import com.application.stringapp.repository.FinancialGoalRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DataInitializer to populate the financial goals collection with sample data at startup.
 */
@Component
public class FinaceDataInitializer implements CommandLineRunner {

    private final FinancialGoalRepository financialGoalRepository;

    // Constructor to initialize the repository
    public FinaceDataInitializer(FinancialGoalRepository financialGoalRepository) {
        this.financialGoalRepository = financialGoalRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Check if the collection already has data; if not, insert sample data
        if (financialGoalRepository.count() == 0) {
            FinancialGoal goal1 = new FinancialGoal(
                    null, // MongoDB will generate the ID automatically
                    "user1", // Example user ID
                    "Save for a car", // Example goal name
                    new BigDecimal("10000"), // Target amount
                    new BigDecimal("1500"), // Current saved amount
                    LocalDate.of(2025, 12, 31), // Target date
                    false // Goal is not yet achieved
            );

            FinancialGoal goal2 = new FinancialGoal(
                    null,
                    "user2",
                    "Save for vacation",
                    new BigDecimal("5000"),
                    new BigDecimal("2000"),
                    LocalDate.of(2025, 6, 30),
                    false
            );

            // Save the sample data to MongoDB
            financialGoalRepository.save(goal1);
            financialGoalRepository.save(goal2);

            // Print success message to console or log it
            System.out.println("Financial goal data has been successfully initialized.");
        } else {
            // If data already exists, print an alternative message
            System.out.println("Financial goal data already exists.");
        }
    }
}
