package com.application.stringapp.service;

import com.application.stringapp.entity.Budget;
import com.application.stringapp.entity.Category;
import com.application.stringapp.repository.BudgetRepository;
import com.application.stringapp.repository.CategoryRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;

    
    public Budget addBudget(Budget budget) {
        // Validate that the category exists
        if (budget.getCategory() == null || budget.getCategory().getId() == null) {
            throw new IllegalArgumentException("Category is required.");
        }

        Optional<Category> categoryOptional = categoryRepository.findById(budget.getCategory().getId());
        if (categoryOptional.isEmpty()) {
            throw new IllegalArgumentException("Category does not exist.");
        }

        // Validate currency code
        if (!isValidCurrency(budget.getCurrency())) {
            throw new IllegalArgumentException("Invalid currency code: " + budget.getCurrency());
        }

        // Ensure we're using the full category object from the database
        budget.setCategory(categoryOptional.get());

        // Validation: Budget amount must be greater than 0
        if (budget.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Budget amount must be greater than 0.");
        }

        // Validation: Spent amount must be >= 0
        if (budget.getSpent() == null || budget.getSpent().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Spent amount cannot be negative.");
        }

        // Validation: Spent amount cannot exceed budget amount
        if (budget.getSpent().compareTo(budget.getAmount()) > 0) {
            throw new IllegalArgumentException("Spent amount cannot exceed budget amount.");
        }

        // Initialize spent amount if not set
        if (budget.getSpent() == null) {
            budget.setSpent(BigDecimal.ZERO);
        }

        return budgetRepository.save(budget);
    }

    public List<Budget> getBudgetsByUserId(String userId) {
        return budgetRepository.findByUserId(userId);
    }

    public Optional<Budget> updateBudget(String id, Budget updatedBudget) {
        return budgetRepository.findById(id).map(budget -> {
            // Validate that the category exists if it's being updated
            if (updatedBudget.getCategory() != null && updatedBudget.getCategory().getId() != null) {
                Optional<Category> categoryOptional = categoryRepository.findById(updatedBudget.getCategory().getId());
                if (categoryOptional.isEmpty()) {
                    throw new IllegalArgumentException("Category does not exist.");
                }
                budget.setCategory(categoryOptional.get());
            }

            // Validate currency code
            if (!isValidCurrency(updatedBudget.getCurrency())) {
                throw new IllegalArgumentException("Invalid currency code: " + updatedBudget.getCurrency());
            }

            // Validation: Budget amount must be greater than 0
            if (updatedBudget.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Budget amount must be greater than 0.");
            }

            // Validation: Spent amount must be >= 0
            if (updatedBudget.getSpent().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Spent amount cannot be negative.");
            }

            // Validation: Spent amount cannot exceed updated budget amount
            if (updatedBudget.getSpent().compareTo(updatedBudget.getAmount()) > 0) {
                throw new IllegalArgumentException("Spent amount cannot exceed budget amount.");
            }

            budget.setAmount(updatedBudget.getAmount());
            budget.setCurrency(updatedBudget.getCurrency());
            budget.setSpent(updatedBudget.getSpent());
            budget.setStartDate(updatedBudget.getStartDate());
            budget.setEndDate(updatedBudget.getEndDate());

            return budgetRepository.save(budget);
        });
    }

    public void deleteBudget(String id) {
        budgetRepository.deleteById(id);
    }

    public Optional<Budget> updateSpentAmount(String userId, String categoryName, BigDecimal amount) {
        Optional<Category> category = categoryRepository.findByCategoryName(categoryName);

        if (category.isEmpty()) {
            throw new IllegalArgumentException("Category does not exist.");
        }

        return budgetRepository.findByUserIdAndCategory(userId, category.get())
                .map(budget -> {
                    BigDecimal newSpent = budget.getSpent().add(amount);

                    // Validation: Spent amount cannot exceed budget amount
                    if (newSpent.compareTo(budget.getAmount()) > 0) {
                        throw new IllegalArgumentException("Spent amount cannot exceed budget amount.");
                    }

                    budget.setSpent(newSpent);
                    return budgetRepository.save(budget);
                });
    }

       private boolean isValidCurrency(String currencyCode) {
        try {
            Currency.getInstance(currencyCode);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}