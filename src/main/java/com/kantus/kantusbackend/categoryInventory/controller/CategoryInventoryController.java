package com.kantus.kantusbackend.categoryInventory.controller;

import com.kantus.kantusbackend.categoryInventory.dto.CategoryInventoryRequest;
import com.kantus.kantusbackend.categoryInventory.dto.CategoryInventoryResponse;
import com.kantus.kantusbackend.categoryInventory.service.ICategoryInventoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Future: /api/v1/categories-inventory
@RestController
@RequestMapping("/api/categories-inventory")
public class CategoryInventoryController {

    @Autowired
    private ICategoryInventoryService categoryInventoryService;

    @GetMapping
    public List<CategoryInventoryResponse> getAllCategoriesInventory() {
        return categoryInventoryService.getAllCategoriesInventory();
    }

    @GetMapping("/search")
    public Page<CategoryInventoryResponse> searchCategoriesInventory(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return categoryInventoryService.searchCategoriesInventory(name, status, page, size);
    }

    @GetMapping("/{id}")
    public CategoryInventoryResponse getCategoryInventoryById(@PathVariable Integer id) {
        return categoryInventoryService.getCategoryInventoryById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryInventoryResponse createCategoryInventory(@Valid @RequestBody CategoryInventoryRequest request) {
        return categoryInventoryService.createCategoryInventory(request);
    }

    @PutMapping("/{id}")
    public CategoryInventoryResponse updateCategoryInventory(@PathVariable Integer id, @Valid @RequestBody CategoryInventoryRequest request) {
        return categoryInventoryService.updateCategoryInventory(id, request);
    }

    @PatchMapping("/{id}/activate")
    public void activateCategoryInventory(@PathVariable Integer id) {
        categoryInventoryService.activateCategoryInventory(id);
    }

    @PatchMapping("/{id}/deactivate")
    public void deactivateCategoryInventory(@PathVariable Integer id) {
        categoryInventoryService.deactivateCategoryInventory(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategoryInventory(@PathVariable Integer id) {
        categoryInventoryService.deleteCategoryInventory(id);
    }
}
