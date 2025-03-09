package com.application.stringapp.repository;
import org.springframework.stereotype.Repository;
import com.application.stringapp.entity.Category;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

@Repository
public interface CategoryRepository extends MongoRepository<Category, String> {
    Optional<Category> findByCategoryName(String categoryName);
}
