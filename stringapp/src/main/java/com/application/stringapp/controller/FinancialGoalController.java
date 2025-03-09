
// 4️⃣ Financial Goal Controller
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
    @GetMapping("/{userId}")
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
     * Update a financial goal's progress.
     * @return Response with success or error message.
     */
    @PutMapping("/update/{goalId}")
    public ResponseEntity<Map<String, Object>> updateGoal(@PathVariable String goalId, @RequestParam BigDecimal amount) {
        Optional<FinancialGoal> updatedGoal = financialGoalService.updateGoalProgress(goalId, amount);
        return updatedGoal.map(goal -> ResponseEntity.ok(Map.of(
            "message", "Goal progress updated successfully!",
            "goal", goal
        ))).orElseGet(() -> ResponseEntity.status(404).body(Map.of("message", "Goal not found!")));
    }
}
