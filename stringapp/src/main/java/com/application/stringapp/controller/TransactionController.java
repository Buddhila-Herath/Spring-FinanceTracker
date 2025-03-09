package com.application.stringapp.controller;

import com.application.stringapp.entity.Transaction;
import com.application.stringapp.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    // Add a new transaction (Regular User)
    @PostMapping
    public ResponseEntity<Map<String, Object>> addTransaction(@RequestBody Transaction transaction) {
        Transaction savedTransaction = transactionService.addTransaction(transaction);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Transaction added successfully!");
        response.put("transaction", savedTransaction);
        return ResponseEntity.ok(response);
    }

    // Get all transactions (Admin Only)
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAllTransactions() {
        List<Transaction> transactions = transactionService.getAllTransactions();
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Transactions retrieved successfully!");
        response.put("transactions", transactions);
        return ResponseEntity.ok(response);
    }

    // Get transactions for the logged-in user
    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getUserTransactions(@PathVariable String userId) {
        List<Transaction> transactions = transactionService.getTransactionsByUserId(userId);
        if (transactions.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "No transactions found for this user."));
        }
        return ResponseEntity.ok(Map.of(
            "message", "Transactions retrieved successfully!",
            "transactions", transactions
        ));
    }

    // Update a transaction
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateTransaction(@PathVariable String id, @RequestBody Transaction updatedTransaction) {
        Optional<Transaction> updated = transactionService.updateTransaction(id, updatedTransaction);
        if (updated.isPresent()) {
            return ResponseEntity.ok(Map.of(
                "message", "Transaction updated successfully!",
                "transaction", updated.get()
            ));
        } else {
            return ResponseEntity.status(404).body(Map.of("message", "Transaction not found!"));
        }
    }

    // Delete a transaction
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> deleteTransaction(@PathVariable String id) {
        Optional<Transaction> transaction = transactionService.getTransactionsByUserId(id).stream().findFirst();
        if (transaction.isPresent()) {
            transactionService.deleteTransaction(id);
            return ResponseEntity.ok(Map.of("message", "Transaction deleted successfully!"));
        } else {
            return ResponseEntity.status(404).body(Map.of("message", "Transaction not found!"));
        }
    }
}
