package com.application.stringapp.repository;

import com.application.stringapp.entity.Budget;
import com.application.stringapp.entity.Category;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends MongoRepository<Budget, String> {
    List<Budget> findByUserId(String userId);
    Optional<Budget> findByUserIdAndCategory(String userId, Category category);
    List<Budget> findByUserIdAndCategory(String userId, String category);
}
