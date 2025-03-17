package com.application.stringapp.repository;

import com.application.stringapp.entity.Subscription;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends MongoRepository<Subscription, String> {
    List<Subscription> findByUserId(String userId);
    List<Subscription> findByIsActiveAndExpiryDateBefore(boolean isActive, LocalDateTime date);
    Optional<Subscription> findById(String id);
}