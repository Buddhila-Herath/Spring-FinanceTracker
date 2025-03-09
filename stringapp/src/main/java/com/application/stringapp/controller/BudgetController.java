
package com.application.stringapp.controller;

import com.application.stringapp.entity.Budget;
import com.application.stringapp.service.BudgetService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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

    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> addBudget(@RequestBody Budget budget) {
        Budget savedBudget = budgetService.addBudget(budget);
        return ResponseEntity.ok(Map.of(
            "message", "Budget added successfully!",
            "budget", savedBudget
        ));
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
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

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateBudget(@PathVariable String id, @RequestBody Budget updatedBudget) {
        Optional<Budget> updated = budgetService.updateBudget(id, updatedBudget);
        return updated.map(budget -> ResponseEntity.ok(Map.of(
            "message", "Budget updated successfully!",
            "budget", budget
        ))).orElseGet(() -> ResponseEntity.status(404).body(Map.of("message", "Budget not found!")));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> deleteBudget(@PathVariable String id) {
        budgetService.deleteBudget(id);
        return ResponseEntity.ok(Map.of("message", "Budget deleted successfully!"));
    }

    @PostMapping("/track")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> trackSpending(@RequestParam String userId, @RequestParam String category, @RequestParam BigDecimal amount) {
        Optional<Budget> updatedBudget = budgetService.updateSpentAmount(userId, category, amount);
        return updatedBudget.map(budget -> ResponseEntity.ok(Map.of(
            "message", "Spending updated successfully!",
            "budget", budget
        ))).orElseGet(() -> ResponseEntity.status(404).body(Map.of("message", "Budget not found for this category!")));
    }
}
