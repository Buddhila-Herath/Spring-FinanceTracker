package com.application.stringapp.service;

import com.application.stringapp.entity.Budget;
import com.application.stringapp.entity.Category;
import com.application.stringapp.repository.BudgetRepository;
import com.application.stringapp.repository.CategoryRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;

    //budget add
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

    // Validation: Budget amount must be greater than 0 and not null
    if (budget.getAmount() == null) {
        throw new IllegalArgumentException("Budget amount cannot be null.");
    }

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

    // Validate start date (it should not be null)
    if (budget.getStartDate() == null) {
        throw new IllegalArgumentException("Start date is required.");
    }

    // Automatically generate end date if not provided (one month ahead from start date)
    if (budget.getEndDate() == null) {
        LocalDate endDate = budget.getStartDate().plusMonths(1); // Adding 1 month to start date
        budget.setEndDate(endDate);
    }

    return budgetRepository.save(budget);
}


    //find budget by user id
    public List<Budget> getBudgetsByUserId(String userId) {
        return budgetRepository.findByUserId(userId);
    }

    //update budget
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
            if (updatedBudget.getAmount() == null) {
                throw new IllegalArgumentException("Budget amount cannot be null.");
            }
    
            if (updatedBudget.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Budget amount must be greater than 0.");
            }
    
            // Validation: Spent amount must be >= 0
            if (updatedBudget.getSpent() == null || updatedBudget.getSpent().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Spent amount cannot be negative.");
            }
    
            // Validation: Spent amount cannot exceed updated budget amount
            if (updatedBudget.getSpent().compareTo(updatedBudget.getAmount()) > 0) {
                throw new IllegalArgumentException("Spent amount cannot exceed budget amount.");
            }
    
            // Automatically generate end date if not provided (one month ahead from start date)
            if (updatedBudget.getStartDate() == null) {
                throw new IllegalArgumentException("Start date is required.");
            }
    
            if (updatedBudget.getEndDate() == null) {
                // Automatically calculate end date one month ahead from the start date if not provided
                updatedBudget.setEndDate(updatedBudget.getStartDate().plusMonths(1));
            }
    
            // Set the updated values to the existing budget
            budget.setAmount(updatedBudget.getAmount());
            budget.setCurrency(updatedBudget.getCurrency());
            budget.setSpent(updatedBudget.getSpent());
            budget.setStartDate(updatedBudget.getStartDate());
            budget.setEndDate(updatedBudget.getEndDate());
    
            // Save the updated budget
            return budgetRepository.save(budget);
        });
    }
    
    //delete budget
    public void deleteBudget(String id) {
        // Check if the budget exists before deleting
        Optional<Budget> budget = budgetRepository.findById(id);
        if (budget.isEmpty()) {
            throw new IllegalArgumentException("Budget not found with id: " + id);
        }
        budgetRepository.deleteById(id);
    }
    

//track
public Optional<Budget> updateSpentAmount(String userId, String categoryName, BigDecimal amount) {
    // Check if the category exists
    Optional<Category> category = categoryRepository.findByCategoryName(categoryName);
    if (category.isEmpty()) {
        throw new IllegalArgumentException("Category does not exist.");
    }

    // Find the budget for the user and category
    Optional<Budget> budgetOptional = budgetRepository.findByUserIdAndCategory(userId, category.get());
    
    // If the budget is not found, return Optional.empty()
    if (budgetOptional.isEmpty()) {
        return Optional.empty();
    }

    // Update the spent amount if budget is found
    Budget budget = budgetOptional.get();
    BigDecimal newSpent = budget.getSpent().add(amount);

    // Validate: Spent amount cannot exceed budget amount
    if (newSpent.compareTo(budget.getAmount()) > 0) {
        throw new IllegalArgumentException("Spent amount cannot exceed budget amount.");
    }

    // Set the new spent amount and save the budget
    budget.setSpent(newSpent);
    return Optional.of(budgetRepository.save(budget));  // Save and return the updated budget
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