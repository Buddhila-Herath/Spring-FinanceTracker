

package com.application.stringapp.config;

import com.application.stringapp.entity.Transaction;
import com.application.stringapp.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TransactionDataInitializer {

    private final TransactionRepository transactionRepository;

    @EventListener(ApplicationReadyEvent.class)
    public void initTransactions() {
        if (transactionRepository.count() == 0) {  // Only insert if the collection is empty
            System.out.println("✅ Initializing sample transactions...");

            Transaction sampleTransaction = new Transaction(
                null,  // MongoDB will generate an ID
                "67c73a827f5930133fd9475f",  // Replace with an existing userId from your DB
                "Expense",
                BigDecimal.valueOf(50.75),
                "Food",
                "Dinner at a restaurant",
                List.of("#dining", "#weekend"),
                LocalDate.now(),
                false
            );

            transactionRepository.save(sampleTransaction);
            System.out.println("✅ Sample transaction added to MongoDB!");
        } else {
            System.out.println("⚠️ Transactions already exist in MongoDB.");
        }
    }
}
