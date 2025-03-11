package com.application.stringapp.service;

import com.application.stringapp.entity.Budget;
import com.application.stringapp.entity.Category;
import com.application.stringapp.entity.Transaction;
import com.application.stringapp.repository.BudgetRepository;
import com.application.stringapp.repository.CategoryRepository;
import com.application.stringapp.repository.TransactionRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Enhanced service layer for generating comprehensive financial reports with trends,
 * filtering options, and budget notifications.
 */
@AllArgsConstructor
@Service
public class FinancialReportService {
    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;

    /**
     * Generate a summary of income vs expenses for a user.
     */
    public Map<String, Object> getIncomeExpenseSummary(String userId) {
        List<Transaction> transactions = transactionRepository.findByUserId(userId);

        BigDecimal totalIncome = transactions.stream()
                .filter(t -> "Income".equalsIgnoreCase(t.getType()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalExpense = transactions.stream()
                .filter(t -> "Expense".equalsIgnoreCase(t.getType()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal netSavings = totalIncome.subtract(totalExpense);
        
        // Calculate savings rate as a percentage if income is not zero
        BigDecimal savingsRate = BigDecimal.ZERO;
        if (totalIncome.compareTo(BigDecimal.ZERO) > 0) {
            savingsRate = netSavings.multiply(new BigDecimal("100"))
                .divide(totalIncome, 2, RoundingMode.HALF_UP);
        }

        // Get transaction count
        long incomeTransactionCount = transactions.stream()
                .filter(t -> "Income".equalsIgnoreCase(t.getType()))
                .count();
                
        long expenseTransactionCount = transactions.stream()
                .filter(t -> "Expense".equalsIgnoreCase(t.getType()))
                .count();

        Map<String, Object> result = new HashMap<>();
        result.put("totalIncome", totalIncome);
        result.put("totalExpense", totalExpense);
        result.put("netSavings", netSavings);
        result.put("savingsRate", savingsRate);
        result.put("incomeTransactionCount", incomeTransactionCount);
        result.put("expenseTransactionCount", expenseTransactionCount);
        result.put("totalTransactionCount", transactions.size());
        
        return result;
    }

    /**
     * Generate spending trends for a user over a given period.
     */
    public Map<String, Object> getSpendingTrends(String userId, LocalDate startDate, LocalDate endDate) {
        List<Transaction> transactions = transactionRepository.findByUserId(userId);

        // Filter transactions by date range
        List<Transaction> filteredTransactions = transactions.stream()
                .filter(t -> !t.getDate().isBefore(startDate) && !t.getDate().isAfter(endDate))
                .collect(Collectors.toList());

        // Group expenses by date
        Map<LocalDate, BigDecimal> expensesByDate = filteredTransactions.stream()
                .filter(t -> "Expense".equalsIgnoreCase(t.getType()))
                .collect(Collectors.groupingBy(
                        Transaction::getDate,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)));

        // Group income by date
        Map<LocalDate, BigDecimal> incomeByDate = filteredTransactions.stream()
                .filter(t -> "Income".equalsIgnoreCase(t.getType()))
                .collect(Collectors.groupingBy(
                        Transaction::getDate,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)));

        // Group expenses by category
        Map<String, BigDecimal> expensesByCategory = new HashMap<>();
        for (Transaction transaction : filteredTransactions) {
            if ("Expense".equalsIgnoreCase(transaction.getType())) {
                String categoryName = getCategoryName(transaction.getCategoryId());
                expensesByCategory.merge(categoryName, transaction.getAmount(), BigDecimal::add);
            }
        }

        // Find top spending categories
        List<Map<String, Object>> topCategories = expensesByCategory.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .limit(5)
                .map(entry -> {
                    Map<String, Object> categoryData = new HashMap<>();
                    categoryData.put("category", entry.getKey());
                    categoryData.put("amount", entry.getValue());
                    return categoryData;
                })
                .collect(Collectors.toList());

        // Group by month for trend analysis
        Map<String, BigDecimal> expensesByMonth = groupTransactionsByMonth(
                filteredTransactions.stream()
                        .filter(t -> "Expense".equalsIgnoreCase(t.getType()))
                        .collect(Collectors.toList())
        );

        Map<String, BigDecimal> incomeByMonth = groupTransactionsByMonth(
                filteredTransactions.stream()
                        .filter(t -> "Income".equalsIgnoreCase(t.getType()))
                        .collect(Collectors.toList())
        );

        // Calculate average daily spending
        BigDecimal totalExpenses = filteredTransactions.stream()
                .filter(t -> "Expense".equalsIgnoreCase(t.getType()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                
        long daysBetween = endDate.toEpochDay() - startDate.toEpochDay() + 1;
        BigDecimal avgDailySpending = daysBetween > 0 
                ? totalExpenses.divide(new BigDecimal(daysBetween), 2, RoundingMode.HALF_UP) 
                : BigDecimal.ZERO;

        // Prepare result
        Map<String, Object> result = new HashMap<>();
        result.put("expensesByDate", expensesByDate);
        result.put("incomeByDate", incomeByDate);
        result.put("expensesByCategory", expensesByCategory);
        result.put("topSpendingCategories", topCategories);
        result.put("expensesByMonth", expensesByMonth);
        result.put("incomeByMonth", incomeByMonth);
        result.put("averageDailySpending", avgDailySpending);
        result.put("dateRange", Map.of("startDate", startDate, "endDate", endDate, "daysCovered", daysBetween));
        
        return result;
    }

    /**
     * Group transactions by month and return a map of month to total amount.
     */
    private Map<String, BigDecimal> groupTransactionsByMonth(List<Transaction> transactions) {
        Map<String, BigDecimal> resultByMonth = new LinkedHashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        transactions.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getDate().format(formatter),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)))
                .entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> resultByMonth.put(entry.getKey(), entry.getValue()));

        return resultByMonth;
    }

    /**
     * Get expenses filtered by category.
     */
    public Map<String, Object> getExpensesByCategory(String userId) {
        List<Transaction> transactions = transactionRepository.findByUserId(userId);
        
        // Create a map to store total expenses by category
        Map<String, BigDecimal> expensesByCategory = new HashMap<>();
        
        // Calculate total expenses for each category
        for (Transaction transaction : transactions) {
            if ("Expense".equalsIgnoreCase(transaction.getType())) {
                String categoryId = transaction.getCategoryId();
                String categoryName = getCategoryName(categoryId);
                
                // Add the transaction amount to the corresponding category
                expensesByCategory.merge(categoryName, transaction.getAmount(), BigDecimal::add);
            }
        }
        
        // Calculate percentage of total expenses for each category
        BigDecimal totalExpenses = expensesByCategory.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        List<Map<String, Object>> categoryDetails = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> entry : expensesByCategory.entrySet()) {
            Map<String, Object> categoryDetail = new HashMap<>();
            categoryDetail.put("category", entry.getKey());
            categoryDetail.put("amount", entry.getValue());
            
            if (totalExpenses.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal percentage = entry.getValue()
                        .multiply(new BigDecimal("100"))
                        .divide(totalExpenses, 2, RoundingMode.HALF_UP);
                categoryDetail.put("percentage", percentage);
            } else {
                categoryDetail.put("percentage", BigDecimal.ZERO);
            }
            
            categoryDetails.add(categoryDetail);
        }
        
        // Sort by amount (highest first)
        categoryDetails.sort((a, b) -> {
            BigDecimal aAmount = (BigDecimal) a.get("amount");
            BigDecimal bAmount = (BigDecimal) b.get("amount");
            return bAmount.compareTo(aAmount);
        });
        
        Map<String, Object> result = new HashMap<>();
        result.put("categoryDetails", categoryDetails);
        result.put("totalExpenses", totalExpenses);
        
        return result;
    }

    /**
     * Get total expenses for a specific category.
     */
    public BigDecimal getTotalExpenseByCategory(String userId, String categoryId) {
        return transactionRepository.findByUserId(userId).stream()
                .filter(t -> "Expense".equalsIgnoreCase(t.getType()) && categoryId.equals(t.getCategoryId()))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Check if user is exceeding budget and notify them.
     */
    public Map<String, Object> checkBudgetStatus(String userId) {
        List<Budget> budgets = budgetRepository.findByUserId(userId);
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> budgetStatuses = new ArrayList<>();
        
        for (Budget budget : budgets) {
            Category category = budget.getCategory();
            if (category != null) {
                String categoryId = category.getId();
                String categoryName = category.getCategoryName();
                
                BigDecimal totalSpent = getTotalExpenseByCategory(userId, categoryId);
                BigDecimal budgetAmount = budget.getAmount();
                BigDecimal remainingBudget = budgetAmount.subtract(totalSpent);
                
                // Calculate percentage used
                BigDecimal percentageUsed = BigDecimal.ZERO;
                if (budgetAmount.compareTo(BigDecimal.ZERO) > 0) {
                    percentageUsed = totalSpent.multiply(new BigDecimal("100"))
                            .divide(budgetAmount, 2, RoundingMode.HALF_UP);
                }
                
                // Determine status message and alert level
                String statusMessage;
                String alertLevel;
                if (totalSpent.compareTo(budgetAmount) > 0) {
                    statusMessage = "Warning: You have exceeded your budget for " + categoryName + "!";
                    alertLevel = "danger";
                } else if (totalSpent.compareTo(budgetAmount.multiply(new BigDecimal("0.8"))) >= 0) {
                    statusMessage = "Alert: You are nearing your budget limit for " + categoryName + "!";
                    alertLevel = "warning";
                } else if (totalSpent.compareTo(budgetAmount.multiply(new BigDecimal("0.5"))) >= 0) {
                    statusMessage = "Notice: You've used more than half of your budget for " + categoryName + ".";
                    alertLevel = "info";
                } else {
                    statusMessage = "Budget is within safe limits.";
                    alertLevel = "success";
                }
                
                Map<String, Object> budgetStatus = new HashMap<>();
                budgetStatus.put("category", categoryName);
                budgetStatus.put("categoryId", categoryId);
                budgetStatus.put("budgetAmount", budgetAmount);
                budgetStatus.put("spent", totalSpent);
                budgetStatus.put("remaining", remainingBudget);
                budgetStatus.put("percentageUsed", percentageUsed);
                budgetStatus.put("statusMessage", statusMessage);
                budgetStatus.put("alertLevel", alertLevel);
                budgetStatus.put("startDate", budget.getStartDate());
                budgetStatus.put("endDate", budget.getEndDate());
                budgetStatus.put("currency", budget.getCurrency());
                
                budgetStatuses.add(budgetStatus);
            }
        }
        
        // Sort budget statuses by percentage used (highest first)
        budgetStatuses.sort((a, b) -> {
            BigDecimal aPercentage = (BigDecimal) a.get("percentageUsed");
            BigDecimal bPercentage = (BigDecimal) b.get("percentageUsed");
            return bPercentage.compareTo(aPercentage);
        });
        
        result.put("budgetStatuses", budgetStatuses);
        
        // Add overall budget health
        boolean anyExceededBudgets = budgetStatuses.stream()
                .anyMatch(status -> ((BigDecimal) status.get("percentageUsed")).compareTo(new BigDecimal("100")) > 0);
        
        boolean anyNearingBudgets = budgetStatuses.stream()
                .anyMatch(status -> {
                    BigDecimal percentage = (BigDecimal) status.get("percentageUsed");
                    return percentage.compareTo(new BigDecimal("80")) >= 0 && 
                           percentage.compareTo(new BigDecimal("100")) <= 0;
                });
        
        String overallStatus;
        String overallAlertLevel;
        if (anyExceededBudgets) {
            overallStatus = "Warning: You have exceeded budgets in some categories.";
            overallAlertLevel = "danger";
        } else if (anyNearingBudgets) {
            overallStatus = "Caution: You are nearing budget limits in some categories.";
            overallAlertLevel = "warning";
        } else {
            overallStatus = "Good: All budgets are within limits.";
            overallAlertLevel = "success";
        }
        
        result.put("overallStatus", overallStatus);
        result.put("overallAlertLevel", overallAlertLevel);
        
        return result;
    }
    
    // /**
    //  * Generate a monthly forecast based on transaction history and recurring transactions.
    //  */
    // public Map<String, Object> generateMonthlyForecast(String userId) {
    //     // Get the user's transactions
    //     List<Transaction> transactions = transactionRepository.findByUserId(userId);
        
    //     // Get current month and next month
    //     YearMonth currentMonth = YearMonth.now();
    //     YearMonth nextMonth = currentMonth.plusMonths(1);
        
    //     // Filter transactions from the last 3 months for trend analysis
    //     LocalDate threeMonthsAgo = LocalDate.now().minusMonths(3);
    //     List<Transaction> recentTransactions = transactions.stream()
    //             .filter(t -> !t.getDate().isBefore(threeMonthsAgo))
    //             .collect(Collectors.toList());
        
    //     // Calculate average monthly income
    //     BigDecimal avgMonthlyIncome = calculateAverageMonthlyAmount(recentTransactions, "Income");
        
    //     // Calculate average monthly expense
    //     BigDecimal avgMonthlyExpense = calculateAverageMonthlyAmount(recentTransactions, "Expense");
        
    //     // Get recurring transactions
    //     List<Transaction> recurringTransactions = transactions.stream()
    //             .filter(Transaction::isRecurring)
    //             .collect(Collectors.toList());
        
    //     // Calculate expected recurring income for next month
    //     BigDecimal expectedRecurringIncome = recurringTransactions.stream()
    //             .filter(t -> "Income".equalsIgnoreCase(t.getType()))
    //             .map(Transaction::getAmount)
    //             .reduce(BigDecimal.ZERO, BigDecimal::add);
        
    //     // Calculate expected recurring expenses for next month
    //     BigDecimal expectedRecurringExpense = recurringTransactions.stream()
    //             .filter(t -> "Expense".equalsIgnoreCase(t.getType()))
    //             .map(Transaction::getAmount)
    //             .reduce(BigDecimal.ZERO, BigDecimal::add);
        
    //     // Forecast next month's income (based on average + recurring)
    //     BigDecimal forecastedIncome = avgMonthlyIncome.add(expectedRecurringIncome)
    //             .divide(new BigDecimal("2"), 2, RoundingMode.HALF_UP);
        
    //     // Forecast next month's expenses (based on average + recurring)
    //     BigDecimal forecastedExpense = avgMonthlyExpense.add(expectedRecurringExpense)
    //             .divide(new BigDecimal("2"), 2, RoundingMode.HALF_UP);
        
    //     // Calculate expected savings
    //     BigDecimal forecastedSavings = forecastedIncome.subtract(forecastedExpense);
        
    //     // Expected savings rate
    //     BigDecimal forecastedSavingsRate = BigDecimal.ZERO;
    //     if (forecastedIncome.compareTo(BigDecimal.ZERO) > 0) {
    //         forecastedSavingsRate = forecastedSavings.multiply(new BigDecimal("100"))
    //                 .divide(forecastedIncome, 2, RoundingMode.HALF_UP);
    //     }
        
    //     // Prepare forecast by category
    //     Map<String, BigDecimal> expensesByCategory = new HashMap<>();
    //     for (Transaction transaction : recentTransactions) {
    //         if ("Expense".equalsIgnoreCase(transaction.getType())) {
    //             String categoryName = getCategoryName(transaction.getCategoryId());
    //             expensesByCategory.merge(categoryName, transaction.getAmount(), BigDecimal::add);
    //         }
    //     }
        
    //     // Normalize to monthly average
    //     int numberOfMonths = 3; // We're looking at 3 months of history
    //     for (Map.Entry<String, BigDecimal> entry : expensesByCategory.entrySet()) {
    //         entry.setValue(entry.getValue().divide(new BigDecimal(numberOfMonths), 2, RoundingMode.HALF_UP));
    //     }
        
    //     // Check for potential budget overruns next month
    //     List<Map<String, Object>> potentialOverruns = new ArrayList<>();
        
    //     for (Budget budget : budgetRepository.findByUserId(userId)) {
    //         Category category = budget.getCategory();
    //         if (category != null) {
    //             String categoryName = category.getCategoryName();
    //             BigDecimal monthlyBudget = budget.getAmount();
    //             BigDecimal forecastedExpenseForCategory = expensesByCategory.getOrDefault(
    //                     categoryName, BigDecimal.ZERO);
                
    //             if (forecastedExpenseForCategory.compareTo(monthlyBudget) > 0) {
    //                 Map<String, Object> overrun = new HashMap<>();
    //                 overrun.put("category", categoryName);
    //                 overrun.put("budget", monthlyBudget);
    //                 overrun.put("forecasted", forecastedExpenseForCategory);
    //                 overrun.put("difference", forecastedExpenseForCategory.subtract(monthlyBudget));
                    
    //                 BigDecimal overrunPercentage = forecastedExpenseForCategory
    //                         .multiply(new BigDecimal("100"))
    //                         .divide(monthlyBudget, 2, RoundingMode.HALF_UP)
    //                         .subtract(new BigDecimal("100"));
                    
    //                 overrun.put("overrunPercentage", overrunPercentage);
    //                 potentialOverruns.add(overrun);
    //             }
    //         }
    //     }
        
    //     // Sort potential overruns by percentage (highest first)
    //     potentialOverruns.sort((a, b) -> {
    //         BigDecimal aPercentage = (BigDecimal) a.get("overrunPercentage");
    //         BigDecimal bPercentage = (BigDecimal) b.get("overrunPercentage");
    //         return bPercentage.compareTo(aPercentage);
    //     });
        
    //     // Prepare the result
    //     Map<String, Object> forecast = new HashMap<>();
    //     forecast.put("currentMonth", currentMonth.toString());
    //     forecast.put("forecastMonth", nextMonth.toString());
    //     forecast.put("forecastedIncome", forecastedIncome);
    //     forecast.put("forecastedExpense", forecastedExpense);
    //     forecast.put("forecastedSavings", forecastedSavings);
    //     forecast.put("forecastedSavingsRate", forecastedSavingsRate);
    //     forecast.put("categoryForecasts", expensesByCategory);
    //     forecast.put("potentialOverruns", potentialOverruns);
    //     forecast.put("recurringIncomeTotal", expectedRecurringIncome);
    //     forecast.put("recurringExpenseTotal", expectedRecurringExpense);
        
    //     return forecast;
    // }
    
    /**
     * Calculate the average monthly amount for a specific transaction type.
     */
    private BigDecimal calculateAverageMonthlyAmount(List<Transaction> transactions, String type) {
        // Group by month
        Map<YearMonth, BigDecimal> amountsByMonth = transactions.stream()
                .filter(t -> type.equalsIgnoreCase(t.getType()))
                .collect(Collectors.groupingBy(
                        t -> YearMonth.from(t.getDate()),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)));
        
        // Calculate average
        if (amountsByMonth.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal totalAmount = amountsByMonth.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return totalAmount.divide(new BigDecimal(amountsByMonth.size()), 2, RoundingMode.HALF_UP);
    }
    
    
    /**
     * Helper method to get category name by ID
     */
    private String getCategoryName(String categoryId) {
        return categoryRepository.findById(categoryId)
                .map(Category::getCategoryName)
                .orElse("Unknown Category");
    }
}