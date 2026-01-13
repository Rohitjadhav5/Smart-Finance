package com.finance.controller;

import com.finance.dao.CategoryDAO;
import com.finance.dto.ApiResponse;
import com.finance.model.Category;
import com.finance.model.TransactionType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for category operations.
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryDAO categoryDAO = new CategoryDAO();

    @GetMapping
    public ResponseEntity<ApiResponse<List<Category>>> getAllCategories() {
        List<Category> categories = categoryDAO.findDefaultCategories();
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    @GetMapping("/income")
    public ResponseEntity<ApiResponse<List<Category>>> getIncomeCategories() {
        List<Category> categories = categoryDAO.findByType(TransactionType.INCOME);
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    @GetMapping("/expense")
    public ResponseEntity<ApiResponse<List<Category>>> getExpenseCategories() {
        List<Category> categories = categoryDAO.findByType(TransactionType.EXPENSE);
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Category>> getCategory(@PathVariable Long id) {
        return categoryDAO.findById(id)
                .map(cat -> ResponseEntity.ok(ApiResponse.success(cat)))
                .orElse(ResponseEntity.notFound().build());
    }
}
