package com.application.stringapp.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.application.stringapp.entity.UserEntity;


public interface UserRepository extends MongoRepository<UserEntity,String>{

    Optional<UserEntity> findByUsername(String username);
}
