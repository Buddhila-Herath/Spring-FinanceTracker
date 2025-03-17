package com.application.stringapp.service;

import com.application.stringapp.entity.FinancialGoal;
import com.application.stringapp.repository.FinancialGoalRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service layer handling business logic for financial goals.
 */
@AllArgsConstructor
@Service
public class FinancialGoalService {
    private final FinancialGoalRepository financialGoalRepository;

    /**
     * Create a new financial goal.
     */
    public FinancialGoal createGoal(FinancialGoal goal) {
        return financialGoalRepository.save(goal);
    }

    /**
     * Retrieve all financial goals for a specific user.
     */
    public List<FinancialGoal> getUserGoals(String userId) {
        return financialGoalRepository.findByUserId(userId);
    }

    /**
     * Retrieve all financial goals.
     */
    public List<FinancialGoal> getAllGoals() {
        return financialGoalRepository.findAll();
    }

    /**
     * Update the saved amount for a goal and mark it as achieved if the target is
     * met.
     */
    public Optional<FinancialGoal> updateGoalProgress(String goalId, BigDecimal amount) {
        return financialGoalRepository.findById(goalId).map(goal -> {
            goal.setSavedAmount(goal.getSavedAmount().add(amount));
            if (goal.getSavedAmount().compareTo(goal.getTargetAmount()) >= 0) {
                goal.setAchieved(true);
            }
            return financialGoalRepository.save(goal);
        });
    }

    /**
     * Retrieve a financial goal by ID.
     */
    public Optional<FinancialGoal> getGoalById(String goalId) {
        return financialGoalRepository.findById(goalId);
    }

    /**
     * Delete a financial goal by ID.
     * 
     * @return true if deleted, false if goal not found.
     */
    public boolean deleteGoal(String goalId) {
        if (financialGoalRepository.existsById(goalId)) {
            financialGoalRepository.deleteById(goalId);
            return true;
        }
        return false;
    }
}
