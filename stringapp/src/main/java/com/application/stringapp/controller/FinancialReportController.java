package com.application.stringapp.controller;

import com.application.stringapp.service.FinancialReportService;
import com.application.stringapp.service.JWTService;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/**
 * Enhanced controller for financial report endpoints with comprehensive reporting capabilities.
 */
@RestController
@RequestMapping("/api/v1/reports")
@AllArgsConstructor
public class FinancialReportController {
    private final FinancialReportService financialReportService;
    private final JWTService jwtService;

    /**
     * Get income vs expense summary for the authenticated user.
     */
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getIncomeExpenseSummary(HttpServletRequest request) {
        String userIdFromJwt = jwtService.getusername(jwtService.extractJwtFromCookie(request));
        
        if (userIdFromJwt == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized access"));
        }
        
        Map<String, Object> summary = financialReportService.getIncomeExpenseSummary(userIdFromJwt);
        return ResponseEntity.ok(summary);
    }

    /**
     * Get spending trends for the authenticated user between a given date range.
     */
    @GetMapping("/trends")
    public ResponseEntity<Map<String, Object>> getSpendingTrends(
            HttpServletRequest request,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        String userIdFromJwt = jwtService.getusername(jwtService.extractJwtFromCookie(request));
        
        if (userIdFromJwt == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized access"));
        }
        
        // Default to current month if dates not provided
        LocalDate now = LocalDate.now();
        if (startDate == null) {
            startDate = now.withDayOfMonth(1); // First day of current month
        }
        if (endDate == null) {
            endDate = now; // Current date
        }
        
        Map<String, Object> trends = financialReportService.getSpendingTrends(userIdFromJwt, startDate, endDate);
        return ResponseEntity.ok(trends);
    }

    /**
     * Get expenses grouped by category for the authenticated user.
     */
    @GetMapping("/expenses-by-category")
    public ResponseEntity<Map<String, Object>> getExpensesByCategory(HttpServletRequest request) {
        String userIdFromJwt = jwtService.getusername(jwtService.extractJwtFromCookie(request));
        
        if (userIdFromJwt == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized access"));
        }
        
        Map<String, Object> categoryExpenses = financialReportService.getExpensesByCategory(userIdFromJwt);
        return ResponseEntity.ok(categoryExpenses);
    }

    /**
     * Get total expenses for a specific category.
     */
    @GetMapping("/category-total/{categoryId}")
    public ResponseEntity<Map<String, Object>> getTotalExpenseByCategory(
            HttpServletRequest request,
            @PathVariable String categoryId) {
        
        String userIdFromJwt = jwtService.getusername(jwtService.extractJwtFromCookie(request));
        
        if (userIdFromJwt == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized access"));
        }
        
        BigDecimal total = financialReportService.getTotalExpenseByCategory(userIdFromJwt, categoryId);
        return ResponseEntity.ok(Map.of("categoryId", categoryId, "totalExpense", total));
    }

    /**
     * Check budget status for the authenticated user.
     */
    @GetMapping("/budget-status")
    public ResponseEntity<Map<String, Object>> checkBudgetStatus(HttpServletRequest request) {
        String userIdFromJwt = jwtService.getusername(jwtService.extractJwtFromCookie(request));
        
        if (userIdFromJwt == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized access"));
        }
        
        Map<String, Object> budgetStatus = financialReportService.checkBudgetStatus(userIdFromJwt);
        return ResponseEntity.ok(budgetStatus);
    }

    /**
     * Generate a monthly forecast based on transaction history.
     */
    // @GetMapping("/forecast")
    // public ResponseEntity<Map<String, Object>> generateMonthlyForecast(HttpServletRequest request) {
    //     String userIdFromJwt = jwtService.getusername(jwtService.extractJwtFromCookie(request));
        
    //     if (userIdFromJwt == null) {
    //         return ResponseEntity.status(401).body(Map.of("error", "Unauthorized access"));
    //     }
        
    //     Map<String, Object> forecast = financialReportService.generateMonthlyForecast(userIdFromJwt);
    //     return ResponseEntity.ok(forecast);
    // }


}