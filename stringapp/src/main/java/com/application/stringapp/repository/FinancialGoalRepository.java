// 2️ Financial Goal Repository
package com.application.stringapp.repository;

import com.application.stringapp.entity.FinancialGoal;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

/**
 * Repository interface for managing financial goals in MongoDB.
 */
public interface FinancialGoalRepository extends MongoRepository<FinancialGoal, String> {
    List<FinancialGoal> findByUserId(String userId);
}