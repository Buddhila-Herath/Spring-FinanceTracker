package com.application.stringapp.controller;

import com.application.stringapp.entity.FinancialGoal;
import com.application.stringapp.service.FinancialGoalService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Controller handling API endpoints for financial goals.
 */
@RestController
@RequestMapping("/api/v1/goals")
@AllArgsConstructor
public class FinancialGoalController {
    private final FinancialGoalService financialGoalService;

    /**
     * Create a new financial goal.
     * @return Response with success message and created goal.
     */
    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> createGoal(@RequestBody FinancialGoal goal) {
        if (goal.getUserId() == null || goal.getUserId().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "User ID is required."));
        }
        if (goal.getTargetAmount() == null || goal.getTargetAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body(Map.of("message", "Target amount must be greater than zero."));
        }
        FinancialGoal savedGoal = financialGoalService.createGoal(goal);
        return ResponseEntity.ok(Map.of(
            "message", "Financial goal created successfully!",
            "goal", savedGoal
        ));
    }

    /**
     * Retrieve all goals for a specific user.
     * @return List of financial goals for the user.
     */
    @GetMapping("/find-goal/{userId}")
    public ResponseEntity<Map<String, Object>> getUserGoals(@PathVariable String userId) {
        List<FinancialGoal> goals = financialGoalService.getUserGoals(userId);
        if (goals.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "No financial goals found for this user."));
        }
        return ResponseEntity.ok(Map.of(
            "message", "Financial goals retrieved successfully!",
            "goals", goals
        ));
    }

    /**
     * Retrieve all financial goals.
     * @return List of all financial goals.
     */
    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllGoals() {
        List<FinancialGoal> goals = financialGoalService.getAllGoals();
        return ResponseEntity.ok(Map.of(
            "message", "All financial goals retrieved successfully!",
            "goals", goals
        ));
    }

    /**
     * Update a financial goal's progress.
     * @return Response with success or error message.
     */
    @PutMapping("/update/{goalId}")
    public ResponseEntity<Map<String, Object>> updateGoal(@PathVariable String goalId, @RequestParam BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body(Map.of("message", "Amount must be greater than zero."));
        }
        Optional<FinancialGoal> updatedGoal = financialGoalService.updateGoalProgress(goalId, amount);
        return updatedGoal.map(goal -> ResponseEntity.ok(Map.of(
            "message", "Goal progress updated successfully!",
            "goal", goal
        ))).orElseGet(() -> ResponseEntity.status(404).body(Map.of("message", "Goal not found!")));
    }

    /**
     * Delete a financial goal with confirmation.
     */
    @DeleteMapping("/delete/{goalId}")
    public ResponseEntity<Map<String, Object>> deleteGoal(
            @PathVariable String goalId,
            @RequestParam(defaultValue = "no") String confirm) {
        if (!"yes".equalsIgnoreCase(confirm)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Deletion not confirmed. Pass confirm=yes to delete."));
        }
        boolean deleted = financialGoalService.deleteGoal(goalId);
        if (deleted) {
            return ResponseEntity.ok(Map.of("message", "Financial goal deleted successfully!"));
        } else {
            return ResponseEntity.status(404).body(Map.of("message", "Goal not found!"));
        }
    }
}
