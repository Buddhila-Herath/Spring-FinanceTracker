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

        // Validate transaction type
        String type = transaction.getType();
        if (type == null || (!type.equalsIgnoreCase("Income") && !type.equalsIgnoreCase("Expense"))) {
            throw new IllegalArgumentException("Invalid transaction type. Type must be either 'Income' or 'Expense'.");
        }

        // Validate category
        Optional<Category> categoryOpt = categoryRepository.findById(transaction.getCategoryId());
        if (categoryOpt.isEmpty()) {
            throw new IllegalArgumentException("Invalid Category ID");
        }

        // Validate budget and update balance
        Optional<Budget> budgetOpt = budgetRepository.findByUserIdAndCategory(transaction.getUserId(), categoryOpt.get());
        if (budgetOpt.isPresent()) {
            Budget budget = budgetOpt.get();
            
            if ("Expense".equalsIgnoreCase(type)) {
                // For expenses, check if there's enough budget and update the spent amount
                if (budget.getAmount().subtract(budget.getSpent()).compareTo(transaction.getAmount()) < 0) {
                    throw new IllegalArgumentException("Insufficient Budget");
                }
                budget.setSpent(budget.getSpent().add(transaction.getAmount()));
            } else if ("Income".equalsIgnoreCase(type)) {
                // For income, add to the budget amount
                budget.setAmount(budget.getAmount().add(transaction.getAmount()));
            }
            
            // Save the updated budget
            budgetRepository.save(budget);
        } else {
            throw new IllegalArgumentException("No budget found for this user and category");
        }

        // Save transaction
        Transaction savedTransaction = transactionRepository.save(transaction);

        return new TransactionDTO(
            savedTransaction.getId(),
            // savedTransaction.getUserId(),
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
        Optional<Transaction> existingTransactionOpt = transactionRepository.findById(id);
        
        if (existingTransactionOpt.isPresent()) {
            Transaction existingTransaction = existingTransactionOpt.get();
            
            // Validate transaction type
            String newType = updatedTransaction.getType();
            if (newType == null || (!newType.equalsIgnoreCase("Income") && !newType.equalsIgnoreCase("Expense"))) {
                throw new IllegalArgumentException("Invalid transaction type. Type must be either 'Income' or 'Expense'.");
            }
            
            // Adjust the budget based on the transaction update
            String userId = existingTransaction.getUserId();
            Optional<Category> categoryOpt = categoryRepository.findById(existingTransaction.getCategoryId());
            
            if (categoryOpt.isPresent()) {
                Optional<Budget> budgetOpt = budgetRepository.findByUserIdAndCategory(userId, categoryOpt.get());
                
                if (budgetOpt.isPresent()) {
                    Budget budget = budgetOpt.get();
                    
                    // Revert the effects of the old transaction
                    if ("Expense".equalsIgnoreCase(existingTransaction.getType())) {
                        budget.setSpent(budget.getSpent().subtract(existingTransaction.getAmount()));
                    } else if ("Income".equalsIgnoreCase(existingTransaction.getType())) {
                        budget.setAmount(budget.getAmount().subtract(existingTransaction.getAmount()));
                    }
                    
                    // Apply the effects of the new transaction
                    if ("Expense".equalsIgnoreCase(newType)) {
                        if (budget.getAmount().subtract(budget.getSpent()).compareTo(updatedTransaction.getAmount()) < 0) {
                            throw new IllegalArgumentException("Insufficient Budget for updated expense");
                        }
                        budget.setSpent(budget.getSpent().add(updatedTransaction.getAmount()));
                    } else if ("Income".equalsIgnoreCase(newType)) {
                        budget.setAmount(budget.getAmount().add(updatedTransaction.getAmount()));
                    }
                    
                    budgetRepository.save(budget);
                }
            }
            
            // Preserve the ID and save the updated transaction
            updatedTransaction.setId(id);
            return Optional.of(transactionRepository.save(updatedTransaction));
        }
        
        return Optional.empty();
    }

    public void deleteTransaction(String id) {
        Optional<Transaction> transactionOpt = transactionRepository.findById(id);
        
        if (transactionOpt.isPresent()) {
            Transaction transaction = transactionOpt.get();
            
            // Adjust the budget when deleting a transaction
            Optional<Category> categoryOpt = categoryRepository.findById(transaction.getCategoryId());
            
            if (categoryOpt.isPresent()) {
                Optional<Budget> budgetOpt = budgetRepository.findByUserIdAndCategory(
                    transaction.getUserId(), categoryOpt.get()
                );
                
                if (budgetOpt.isPresent()) {
                    Budget budget = budgetOpt.get();
                    
                    // Revert the effects of the transaction being deleted
                    if ("Expense".equalsIgnoreCase(transaction.getType())) {
                        budget.setSpent(budget.getSpent().subtract(transaction.getAmount()));
                    } else if ("Income".equalsIgnoreCase(transaction.getType())) {
                        budget.setAmount(budget.getAmount().subtract(transaction.getAmount()));
                    }
                    
                    budgetRepository.save(budget);
                }
            }
            
            // Delete the transaction
            transactionRepository.deleteById(id);
        }
    }
}