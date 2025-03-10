
package com.application.stringapp.service;

import com.application.stringapp.dto.TransactionDTO;
import com.application.stringapp.entity.Budget;
import com.application.stringapp.entity.Category;
import com.application.stringapp.entity.Transaction;
import com.application.stringapp.repository.BudgetRepository;
import com.application.stringapp.repository.CategoryRepository;
import com.application.stringapp.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final BudgetRepository budgetRepository;
    private final JWTService jwtService;

    public TransactionDTO addTransaction(Transaction transaction, String userIdFromJwt) {
        // Ensure that the provided userId matches the userId in the JWT
        // if (!transaction.getUserId().equals(userIdFromJwt)) {
        //     throw new IllegalArgumentException("User ID does not match the logged-in user.");
        // }

        // Validate category
        Optional<Category> categoryOpt = categoryRepository.findById(transaction.getCategoryId());
        if (categoryOpt.isEmpty()) {
            throw new IllegalArgumentException("Invalid Category ID");
        }

        // Validate budget and update balance
        Optional<Budget> budgetOpt = budgetRepository.findByUserIdAndCategory(transaction.getUserId(), categoryOpt.get());
        if (budgetOpt.isPresent()) {
            Budget budget = budgetOpt.get();
            if ("Expense".equalsIgnoreCase(transaction.getType())) {
                if (budget.getAmount().subtract(budget.getSpent()).compareTo(transaction.getAmount()) < 0) {
                    throw new IllegalArgumentException("Insufficient Budget");
                }
                budget.setSpent(budget.getSpent().add(transaction.getAmount()));
            } else {
                budget.setAmount(budget.getAmount().add(transaction.getAmount()));
            }
            budgetRepository.save(budget);
        } else {
            throw new IllegalArgumentException("No budget found for this user and category");
        }

        // Save transaction
        Transaction savedTransaction = transactionRepository.save(transaction);

        return new TransactionDTO(
            savedTransaction.getId(),
            savedTransaction.getUserId(),
            savedTransaction.getBudgetId(),
            savedTransaction.getType(),
            savedTransaction.getAmount(),
            categoryOpt.get().getCategoryName(),
            savedTransaction.getDescription(),
            savedTransaction.getTags(),
            savedTransaction.getDate(),
            savedTransaction.isRecurring()
        );
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public List<Transaction> getTransactionsByUserId(String userId) {
        return transactionRepository.findByUserId(userId);
    }

    public Optional<Transaction> updateTransaction(String id, Transaction updatedTransaction) {
        if (transactionRepository.existsById(id)) {
            updatedTransaction.setId(id);
            return Optional.of(transactionRepository.save(updatedTransaction));
        }
        return Optional.empty();
    }

    public void deleteTransaction(String id) {
        transactionRepository.deleteById(id);
    }
}
