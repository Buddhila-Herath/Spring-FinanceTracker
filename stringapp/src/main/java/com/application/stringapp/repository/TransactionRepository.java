package com.application.stringapp.repository;


import com.application.stringapp.entity.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransactionRepository extends MongoRepository<Transaction, String> {
    
    // Find all transactions for a specific user
    List<Transaction> findByUserId(String userId);
}