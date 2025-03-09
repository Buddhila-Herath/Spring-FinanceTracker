// // 5️⃣ Financial Report Service
// package com.application.stringapp.service;

// import com.application.stringapp.entity.Transaction;
// import com.application.stringapp.entity.Budget;
// import com.application.stringapp.repository.TransactionRepository;
// import com.application.stringapp.repository.BudgetRepository;
// import lombok.AllArgsConstructor;
// import org.springframework.stereotype.Service;

// import java.math.BigDecimal;
// import java.time.LocalDate;
// import java.util.List;
// import java.util.Map;
// import java.util.stream.Collectors;

// /**
//  * Service layer for generating financial reports with trends, filtering
//  * options, and budget notifications.
//  */
// @AllArgsConstructor
// @Service
// public class FinancialReportService {
//     private final TransactionRepository transactionRepository;
//     private final BudgetRepository budgetRepository;

//     /**
//      * Generate a summary of income vs expenses for a user.
//      */
//     public Map<String, BigDecimal> getIncomeExpenseSummary(String userId) {
//         List<Transaction> transactions = transactionRepository.findByUserId(userId);

//         BigDecimal totalIncome = transactions.stream()
//                 .filter(t -> "Income".equalsIgnoreCase(t.getType()))
//                 .map(Transaction::getAmount)
//                 .reduce(BigDecimal.ZERO, BigDecimal::add);

//         BigDecimal totalExpense = transactions.stream()
//                 .filter(t -> "Expense".equalsIgnoreCase(t.getType()))
//                 .map(Transaction::getAmount)
//                 .reduce(BigDecimal.ZERO, BigDecimal::add);

//         return Map.of("totalIncome", totalIncome, "totalExpense", totalExpense);
//     }

//     /**
//      * Generate spending trends for a user over a given period.
//      */
//     public Map<LocalDate, BigDecimal> getSpendingTrends(String userId, LocalDate startDate, LocalDate endDate) {
//         List<Transaction> transactions = transactionRepository.findByUserId(userId);

//         return transactions.stream()
//                 .filter(t -> "Expense".equalsIgnoreCase(t.getType()) &&
//                         !t.getDate().isBefore(startDate) && !t.getDate().isAfter(endDate))
//                 .collect(Collectors.groupingBy(Transaction::getDate,
//                         Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)));
//     }

//     /**
//      * Get expenses filtered by category.
//      */
//     public BigDecimal getTotalExpenseByCategory(String userId, String category) {
//         return transactionRepository.findByUserId(userId).stream()
//                 .filter(t -> "Expense".equalsIgnoreCase(t.getType()) && t.getCategory().equalsIgnoreCase(category))
//                 .map(Transaction::getAmount)
//                 .reduce(BigDecimal.ZERO, BigDecimal::add);
//     }

//     /**
//      * Check if user is exceeding budget and notify them.
//      */
//     public String checkBudgetStatus(String userId, String category) {
//         List<Budget> budgets = budgetRepository.findByUserIdAndCategory(userId, category);
//         if (budgets.isEmpty()) {
//             return "No budget set for this category.";
//         }
//         Budget budget = budgets.get(0); // Assuming one budget per category
//         BigDecimal totalSpent = getTotalExpenseByCategory(userId, category);

//         if (totalSpent.compareTo(budget.getAmount()) >= 0) {
//             return "Warning: You have exceeded your budget for " + category + "!";
//         } else if (totalSpent.compareTo(budget.getAmount().multiply(new BigDecimal("0.8"))) >= 0) {
//             return "Alert: You are nearing your budget limit for " + category + "!";
//         }
//         return "Budget is within limits.";
//     }
// }
