package com.application.stringapp;

import com.application.stringapp.entity.Budget;
import com.application.stringapp.entity.Category;
import com.application.stringapp.repository.BudgetRepository;
import com.application.stringapp.repository.CategoryRepository;
import com.application.stringapp.service.BudgetService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTest {

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private BudgetService budgetService;

    private Budget budget;
    private Category category;

    @BeforeEach
    void setUp() {
        category = new Category();
        category.setId("category1");
        category.setCategoryName("Food");

        budget = new Budget();
        budget.setId("budget1");
        budget.setCategory(category);
        budget.setAmount(BigDecimal.valueOf(500));
        budget.setSpent(BigDecimal.valueOf(100));
        budget.setCurrency("USD");
        budget.setStartDate(LocalDate.now());
        budget.setEndDate(LocalDate.now().plusMonths(1));
    }

    @Test
    void testAddBudget_Success() {
        when(categoryRepository.findById("category1")).thenReturn(Optional.of(category));
        when(budgetRepository.save(any(Budget.class))).thenReturn(budget);

        Budget savedBudget = budgetService.addBudget(budget);

        assertNotNull(savedBudget);
        assertEquals("Food", savedBudget.getCategory().getCategoryName());
        verify(budgetRepository, times(1)).save(any(Budget.class));
    }

    @Test
    void testAddBudget_InvalidCategory() {
        budget.setCategory(null);
        Exception exception = assertThrows(IllegalArgumentException.class, () -> budgetService.addBudget(budget));
        assertEquals("Category is required.", exception.getMessage());
    }

    @Test
    void testGetBudgetsByUserId() {
        when(budgetRepository.findByUserId("user1")).thenReturn(List.of(budget));

        var budgets = budgetService.getBudgetsByUserId("user1");
        assertFalse(budgets.isEmpty());
        assertEquals(1, budgets.size());
    }

    @Test
    void testUpdateBudget_Success() {
        when(budgetRepository.findById("budget1")).thenReturn(Optional.of(budget));
        when(categoryRepository.findById("category1")).thenReturn(Optional.of(category));
        when(budgetRepository.save(any(Budget.class))).thenReturn(budget);

        Optional<Budget> updatedBudget = budgetService.updateBudget("budget1", budget);

        assertTrue(updatedBudget.isPresent());
        assertEquals(BigDecimal.valueOf(500), updatedBudget.get().getAmount());
    }

    @Test
    void testDeleteBudget() {
        when(budgetRepository.findById("budget1")).thenReturn(Optional.of(budget));
        doNothing().when(budgetRepository).deleteById("budget1");

        budgetService.deleteBudget("budget1");

        verify(budgetRepository, times(1)).deleteById("budget1");
    }

    @Test
    void testUpdateSpentAmount_Success() {
        when(categoryRepository.findByCategoryName("Food")).thenReturn(Optional.of(category));
        when(budgetRepository.findByUserIdAndCategory("user1", category)).thenReturn(Optional.of(budget));
        when(budgetRepository.save(any(Budget.class))).thenReturn(budget);

        Optional<Budget> updatedBudget = budgetService.updateSpentAmount("user1", "Food", BigDecimal.valueOf(50));

        assertTrue(updatedBudget.isPresent());
        assertEquals(BigDecimal.valueOf(150), updatedBudget.get().getSpent());
    }
}
