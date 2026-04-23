package com.kantus.kantusbackend.category.service;

import com.kantus.kantusbackend.category.dto.CategoryRequest;
import com.kantus.kantusbackend.category.dto.CategoryResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ICategoryService {
    CategoryResponse getCategoryById(Integer id);
    List<CategoryResponse> getAllCategories();
    Page<CategoryResponse> searchCategories(String name, Boolean status, int page, int size);
    CategoryResponse createCategory(CategoryRequest request);
    CategoryResponse updateCategory(Integer id, CategoryRequest request);
    void activateCategory(Integer id);
    void deactivateCategory(Integer id);
    boolean existsById(Integer id);
}