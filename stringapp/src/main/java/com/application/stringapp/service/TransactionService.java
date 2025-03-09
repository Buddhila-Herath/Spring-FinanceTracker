package com.application.stringapp.service;


import com.application.stringapp.entity.Transaction;
import com.application.stringapp.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    // Create a new transaction
    public Transaction addTransaction(Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    // Get all transactions (Admin only)
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    // Get transactions for a specific user
    public List<Transaction> getTransactionsByUserId(String userId) {
        return transactionRepository.findByUserId(userId);
    }

    // Update an existing transaction
    public Optional<Transaction> updateTransaction(String id, Transaction updatedTransaction) {
        return transactionRepository.findById(id).map(transaction -> {
            transaction.setType(updatedTransaction.getType());
            transaction.setAmount(updatedTransaction.getAmount());
            transaction.setCategory(updatedTransaction.getCategory());
            transaction.setDescription(updatedTransaction.getDescription());
            transaction.setTags(updatedTransaction.getTags());
            transaction.setDate(updatedTransaction.getDate());
            transaction.setRecurring(updatedTransaction.isRecurring());
            return transactionRepository.save(transaction);
        });
    }

    // Delete a transaction by ID
    public void deleteTransaction(String id) {
        transactionRepository.deleteById(id);
    }
}