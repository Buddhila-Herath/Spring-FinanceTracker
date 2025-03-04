package com.application.stringapp.service;

import com.application.stringapp.entity.Budget;
import com.application.stringapp.repository.BudgetRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;

    public Budget addBudget(Budget budget) {
        budget.setSpent(BigDecimal.ZERO); // Initialize spent amount
        return budgetRepository.save(budget);
    }

    public List<Budget> getBudgetsByUserId(String userId) {
        return budgetRepository.findByUserId(userId);
    }

    public Optional<Budget> updateBudget(String id, Budget updatedBudget) {
        return budgetRepository.findById(id).map(budget -> {
            budget.setAmount(updatedBudget.getAmount());
            budget.setCategory(updatedBudget.getCategory());
            budget.setCurrency(updatedBudget.getCurrency());
            return budgetRepository.save(budget);
        });
    }

    public void deleteBudget(String id) {
        budgetRepository.deleteById(id);
    }

    public Optional<Budget> updateSpentAmount(String userId, String category, BigDecimal amount) {
        return budgetRepository.findByUserId(userId).stream()
                .filter(budget -> budget.getCategory().equalsIgnoreCase(category))
                .findFirst()
                .map(budget -> {
                    budget.setSpent(budget.getSpent().add(amount));
                    return budgetRepository.save(budget);
                });
    }
}
