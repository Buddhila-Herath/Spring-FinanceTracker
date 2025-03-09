package com.application.stringapp.service;

import com.application.stringapp.entity.Category;
import com.application.stringapp.repository.CategoryRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Optional<Category> getCategoryById(String id) {
        return categoryRepository.findById(id);
    }

    public Optional<Category> getCategoryByName(String name) {
        return categoryRepository.findByCategoryName(name);
    }

    public Category addCategory(Category category) {
        // Check if category with the same name already exists
        Optional<Category> existingCategory = categoryRepository.findByCategoryName(category.getCategoryName());
        if (existingCategory.isPresent()) {
            throw new IllegalArgumentException("Category with name '" + category.getCategoryName() + "' already exists.");
        }
        
        return categoryRepository.save(category);
    }

    public Optional<Category> updateCategory(String id, Category updatedCategory) {
        // Check if a different category with the same name already exists
        Optional<Category> existingCategory = categoryRepository.findByCategoryName(updatedCategory.getCategoryName());
        if (existingCategory.isPresent() && !existingCategory.get().getId().equals(id)) {
            throw new IllegalArgumentException("Category with name '" + updatedCategory.getCategoryName() + "' already exists.");
        }
        
        return categoryRepository.findById(id)
                .map(category -> {
                    category.setCategoryName(updatedCategory.getCategoryName());
                    return categoryRepository.save(category);
                });
    }

    public void deleteCategory(String id) {
        categoryRepository.deleteById(id);
    }
}