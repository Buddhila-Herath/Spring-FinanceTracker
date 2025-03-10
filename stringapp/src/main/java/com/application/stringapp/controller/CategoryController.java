package com.application.stringapp.controller;

import com.application.stringapp.entity.Category;
import com.application.stringapp.service.CategoryService;
import com.application.stringapp.service.JWTService;

import jakarta.servlet.http.HttpServlet;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/v1/categories")
@AllArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final JWTService jwtService;

    // ✅ Add Category (Admin Only)
    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addCategory(@RequestBody Category category, HttpServletRequest request) {
        String token = jwtService.extractJwtFromCookie(request);
        String userRole = jwtService.getUserRole(token);

        if (!"ADMIN".equalsIgnoreCase(userRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Only admins can add categories"));
        }

        // ✅ Validate Category Name
        if (category.getCategoryName() == null || category.getCategoryName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Category name cannot be empty"));
        }

        try {
            Category savedCategory = categoryService.addCategory(category);
            return ResponseEntity.ok(Map.of("message", "Category added successfully!", "category", savedCategory));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ✅ Get Category by ID (Public)
    @GetMapping("get-category/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable String id) {
        return categoryService.getCategoryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(null));
    }

    // ✅ Get All Categories (Public)
    @GetMapping("get-all-categories")
    public ResponseEntity<List<Category>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    // ✅ Update Category (Admin Only)
    @PutMapping("update/{id}")
    public ResponseEntity<Map<String, Object>> updateCategory(
            @PathVariable String id,
            @RequestBody Category updatedCategory,
            HttpServletRequest request) {
        String token = jwtService.extractJwtFromCookie(request);
        String userRole = jwtService.getUserRole(token);

        if (!"ADMIN".equalsIgnoreCase(userRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Only admins can update categories"));
        }

        // ✅ Validate Category Name
        if (updatedCategory.getCategoryName() == null || updatedCategory.getCategoryName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Category name cannot be empty"));
        }

        try {
            Optional<Category> result = categoryService.updateCategory(id, updatedCategory);
            return result.map(category -> ResponseEntity.ok(Map.of("message", "Category updated successfully!", "category", category)))
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Category not found")));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

   // ✅ Delete Category (Admin Only)
@DeleteMapping("delete/{id}")
public ResponseEntity<Map<String, String>> deleteCategory(@PathVariable String id, HttpServletRequest request) {
    String token = jwtService.extractJwtFromCookie(request);
    String userRole = jwtService.getUserRole(token);

    if (!"ADMIN".equalsIgnoreCase(userRole)) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Only admins can delete categories"));
    }

    // ✅ Check if category exists before deleting
    if (categoryService.getCategoryById(id).isEmpty()) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Category not found"));
    }

    categoryService.deleteCategory(id);
    return ResponseEntity.ok(Map.of("message", "Category deleted successfully!"));
}

}
