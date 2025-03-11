package com.application.stringapp;

import com.application.stringapp.entity.Budget;
import com.application.stringapp.entity.Category;
import com.application.stringapp.entity.Transaction;
import com.application.stringapp.repository.BudgetRepository;
import com.application.stringapp.repository.CategoryRepository;
import com.application.stringapp.repository.TransactionRepository;
import com.application.stringapp.service.TransactionService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private BudgetRepository budgetRepository;

    @InjectMocks
    private TransactionService transactionService;

    private Transaction transaction;
    private Category category;
    private Budget budget;

    @BeforeEach
    void setUp() {
        category = new Category();
        category.setId("categoryId");
        category.setCategoryName("Food");

        budget = new Budget();
        budget.setId("budgetId");
        budget.setUserId("userId");
        budget.setCategory(category);
        budget.setAmount(BigDecimal.valueOf(1000));
        budget.setSpent(BigDecimal.valueOf(200));

        transaction = new Transaction();
        transaction.setId("transactionId");
        transaction.setUserId("userId");
        transaction.setCategoryId("categoryId");
        transaction.setType("Expense");
        transaction.setAmount(BigDecimal.valueOf(100));
    }

    @Test
    void addTransaction_ValidTransaction_ShouldSaveTransaction() {
        when(categoryRepository.findById("categoryId")).thenReturn(Optional.of(category));
        when(budgetRepository.findByUserIdAndCategory("userId", category)).thenReturn(Optional.of(budget));
        when(transactionRepository.save(transaction)).thenReturn(transaction);

        assertDoesNotThrow(() -> transactionService.addTransaction(transaction, "userId"));
    }

    @Test
    void addTransaction_InvalidCategory_ShouldThrowException() {
        when(categoryRepository.findById("categoryId")).thenReturn(Optional.empty());

        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                transactionService.addTransaction(transaction, "userId"));

        assertEquals("Invalid Category ID", exception.getMessage());
    }

    @Test
    void deleteTransaction_ExistingTransaction_ShouldAdjustBudgetAndDelete() {
        when(transactionRepository.findById("transactionId")).thenReturn(Optional.of(transaction));
        when(categoryRepository.findById("categoryId")).thenReturn(Optional.of(category));
        when(budgetRepository.findByUserIdAndCategory("userId", category)).thenReturn(Optional.of(budget));

        assertDoesNotThrow(() -> transactionService.deleteTransaction("transactionId"));
        verify(transactionRepository, times(1)).deleteById("transactionId");
    }
}
