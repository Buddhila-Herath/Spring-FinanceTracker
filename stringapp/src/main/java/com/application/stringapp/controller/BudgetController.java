package com.application.stringapp.controller;

import com.application.stringapp.entity.Budget;
import com.application.stringapp.service.BudgetService;
import lombok.AllArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/budgets")
@AllArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addBudget(@RequestBody Budget budget) {
        try {
            Budget savedBudget = budgetService.addBudget(budget);
            return ResponseEntity.ok(Map.of(
                "message", "Budget added successfully!",
                "budget", savedBudget
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage()
            ));
        }
    }

    @GetMapping("find-budget/{userId}")
    public ResponseEntity<Map<String, Object>> getUserBudgets(@PathVariable String userId) {
        List<Budget> budgets = budgetService.getBudgetsByUserId(userId);
        if (budgets.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "No budgets found for this user."));
        }
        return ResponseEntity.ok(Map.of(
            "message", "Budgets retrieved successfully!",
            "budgets", budgets
        ));
    }

    @PutMapping("update/{id}")
    public ResponseEntity<Map<String, Object>> updateBudget(@PathVariable String id, @RequestBody Budget updatedBudget) {
        try {
            Optional<Budget> updated = budgetService.updateBudget(id, updatedBudget);
            return updated.map(budget -> ResponseEntity.ok(Map.of(
                "message", "Budget updated successfully!",
                "budget", budget
            ))).orElseGet(() -> ResponseEntity.status(404).body(Map.of("message", "Budget not found!")));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage()
            ));
        }
    }
@DeleteMapping("delete/{id}")
public ResponseEntity<Map<String, String>> deleteBudget(@PathVariable String id) {
    try {
        budgetService.deleteBudget(id);  // Call to delete the budget
        return ResponseEntity.ok(Map.of("message", "Budget deleted successfully!"));
    } catch (IllegalArgumentException e) {
        // Return 404 if the budget was not found
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
    }
}


@PostMapping("/track")
public ResponseEntity<Map<String, Object>> trackSpending(
        @RequestParam String userId,
        @RequestParam String categoryName,
        @RequestParam BigDecimal amount) {
    try {
        // Validate that the amount is positive
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Amount must be greater than zero."));
        }

        // Call the service to update spending
        Optional<Budget> updatedBudget = budgetService.updateSpentAmount(userId, categoryName, amount);

        // Return response based on whether the budget was updated or not
        return updatedBudget.map(budget -> ResponseEntity.ok(Map.of(
                "message", "Spending updated successfully!",
                "budget", budget
        ))).orElseGet(() -> ResponseEntity.status(404).body(Map.of(
                "message", "Budget not found for this category!"
        )));
    } catch (IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage()
        ));
    }
}

}