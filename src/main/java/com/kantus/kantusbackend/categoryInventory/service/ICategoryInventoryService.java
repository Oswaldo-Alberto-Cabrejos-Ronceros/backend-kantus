package com.kantus.kantusbackend.categoryInventory.service;

import com.kantus.kantusbackend.categoryInventory.dto.CategoryInventoryRequest;
import com.kantus.kantusbackend.categoryInventory.dto.CategoryInventoryResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ICategoryInventoryService {
    CategoryInventoryResponse getCategoryInventoryById(Integer id);
    List<CategoryInventoryResponse> getAllCategoriesInventory();
    Page<CategoryInventoryResponse> searchCategoriesInventory(String name, Boolean status, int page, int size);
    CategoryInventoryResponse createCategoryInventory(CategoryInventoryRequest request);
    CategoryInventoryResponse updateCategoryInventory(Integer id, CategoryInventoryRequest request);
    void activateCategoryInventory(Integer id);
    void deactivateCategoryInventory(Integer id);
    void deleteCategoryInventory(Integer id);
    boolean existsById(Integer id);
}