package com.application.stringapp;

import com.application.stringapp.entity.FinancialGoal;
import com.application.stringapp.repository.FinancialGoalRepository;
import com.application.stringapp.service.FinancialGoalService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FinancialGoalServiceTest {

    @Mock
    private FinancialGoalRepository financialGoalRepository;

    @InjectMocks
    private FinancialGoalService financialGoalService;

    private FinancialGoal sampleGoal;

    // @BeforeEach
    // void setUp() {
    //     sampleGoal = new FinancialGoal("1", "user123", "Buy a car", new BigDecimal("5000"), new BigDecimal("1000"), false);
    // }

    @Test
    void testCreateGoal() {
        when(financialGoalRepository.save(sampleGoal)).thenReturn(sampleGoal);
        FinancialGoal createdGoal = financialGoalService.createGoal(sampleGoal);
        assertNotNull(createdGoal);
        assertEquals("Buy a car", createdGoal.getName());
    }

    @Test
    void testGetUserGoals() {
        when(financialGoalRepository.findByUserId("user123")).thenReturn(List.of(sampleGoal));
        List<FinancialGoal> goals = financialGoalService.getUserGoals("user123");
        assertFalse(goals.isEmpty());
        assertEquals(1, goals.size());
    }

    @Test
    void testGetAllGoals() {
        when(financialGoalRepository.findAll()).thenReturn(List.of(sampleGoal));
        List<FinancialGoal> goals = financialGoalService.getAllGoals();
        assertFalse(goals.isEmpty());
    }

    @Test
    void testUpdateGoalProgress() {
        when(financialGoalRepository.findById("1")).thenReturn(Optional.of(sampleGoal));
        when(financialGoalRepository.save(any(FinancialGoal.class))).thenAnswer(i -> i.getArgument(0));
        
        Optional<FinancialGoal> updatedGoal = financialGoalService.updateGoalProgress("1", new BigDecimal("4000"));
        
        assertTrue(updatedGoal.isPresent());
        assertEquals(new BigDecimal("5000"), updatedGoal.get().getSavedAmount());
        assertTrue(updatedGoal.get().isAchieved());
    }

    @Test
    void testDeleteGoal() {
        when(financialGoalRepository.existsById("1")).thenReturn(true);
        doNothing().when(financialGoalRepository).deleteById("1");
        
        boolean deleted = financialGoalService.deleteGoal("1");
        assertTrue(deleted);
    }
}