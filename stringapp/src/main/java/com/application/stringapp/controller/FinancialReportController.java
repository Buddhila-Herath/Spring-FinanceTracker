
// // 6️⃣ Financial Report Controller
// package com.application.stringapp.controller;

// import com.application.stringapp.service.FinancialReportService;
// import lombok.AllArgsConstructor;
// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.*;

// import java.math.BigDecimal;
// import java.time.LocalDate;
// import java.util.Map;

// /**
//  * Controller for financial report endpoints with category filtering and budget
//  * notifications.
//  */
// @RestController
// @RequestMapping("/api/v1/reports")
// @AllArgsConstructor
// public class FinancialReportController {
//     private final FinancialReportService financialReportService;

//     /**
//      * Get income vs expense summary for a user.
//      */
//     @GetMapping("/summary/{userId}")
//     public ResponseEntity<Map<String, BigDecimal>> getIncomeExpenseSummary(@PathVariable String userId) {
//         return ResponseEntity.ok(financialReportService.getIncomeExpenseSummary(userId));
//     }

//     /**
//      * Get spending trends for a user between a given date range.
//      */
//     @GetMapping("/trends/{userId}")
//     public ResponseEntity<Map<LocalDate, BigDecimal>> getSpendingTrends(
//             @PathVariable String userId,
//             @RequestParam LocalDate startDate,
//             @RequestParam LocalDate endDate) {
//         return ResponseEntity.ok(financialReportService.getSpendingTrends(userId, startDate, endDate));
//     }

//     /**
//      * Get total expenses for a user filtered by category.
//      */
//     @GetMapping("/expenses/category/{userId}")
//     public ResponseEntity<Map<String, Object>> getTotalExpenseByCategory(
//             @PathVariable String userId, @RequestParam String category) {
//         BigDecimal totalExpense = financialReportService.getTotalExpenseByCategory(userId, category);
//         return ResponseEntity.ok(Map.of(
//                 "message", "Total expense retrieved successfully!",
//                 "category", category,
//                 "totalExpense", totalExpense));
//     }

//     /**
//      * Check budget status for a user in a given category.
//      */
//     @GetMapping("/budget/status/{userId}")
//     public ResponseEntity<Map<String, String>> checkBudgetStatus(
//             @PathVariable String userId, @RequestParam String category) {
//         String statusMessage = financialReportService.checkBudgetStatus(userId, category);
//         return ResponseEntity.ok(Map.of("message", statusMessage));
//     }
// }