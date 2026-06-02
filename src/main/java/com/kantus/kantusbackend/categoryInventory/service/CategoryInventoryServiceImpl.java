package com.kantus.kantusbackend.categoryInventory.service;

import com.kantus.kantusbackend.categoryInventory.dto.CategoryInventoryRequest;
import com.kantus.kantusbackend.categoryInventory.dto.CategoryInventoryResponse;
import com.kantus.kantusbackend.categoryInventory.entity.CategoryInventory;
import com.kantus.kantusbackend.categoryInventory.mapper.CategoryInventoryMapper;
import com.kantus.kantusbackend.categoryInventory.repository.CategoryInventoryRepository;
import com.kantus.kantusbackend.config.exception.BusinessLogicException;
import com.kantus.kantusbackend.config.exception.DuplicateResourceException;
import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import com.kantus.kantusbackend.productInventory.repository.ProductInventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryInventoryServiceImpl implements ICategoryInventoryService {

    private final CategoryInventoryRepository categoryInventoryRepository;
    private final CategoryInventoryMapper categoryInventoryMapper;
    private final ProductInventoryRepository productInventoryRepository;

    @Autowired
    public CategoryInventoryServiceImpl(CategoryInventoryRepository categoryInventoryRepository,
                                        CategoryInventoryMapper categoryInventoryMapper,
                                        ProductInventoryRepository productInventoryRepository) {
        this.categoryInventoryRepository = categoryInventoryRepository;
        this.categoryInventoryMapper = categoryInventoryMapper;
        this.productInventoryRepository = productInventoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryInventoryResponse getCategoryInventoryById(Integer id) {
        return categoryInventoryRepository.findCategoryInventoryResponseById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría de inventario no encontrada con id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryInventoryResponse> getAllCategoriesInventory() {
        return categoryInventoryRepository.findAllCategoryInventoryResponse();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoryInventoryResponse> searchCategoriesInventory(String name, Boolean status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return categoryInventoryRepository.findCategoriesInventoryWithFilters(name, status, pageable);
    }

    @Override
    @Transactional
    public CategoryInventoryResponse createCategoryInventory(CategoryInventoryRequest request) {
        if (categoryInventoryRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Ya existe una categoría de inventario con el nombre: " + request.getName());
        }

        CategoryInventory categoryInventory = categoryInventoryMapper.toEntity(request);
        categoryInventory.setStatus(true);

        return categoryInventoryMapper.toResponse(categoryInventoryRepository.save(categoryInventory));
    }

    @Override
    @Transactional
    public CategoryInventoryResponse updateCategoryInventory(Integer id, CategoryInventoryRequest request) {
        CategoryInventory categoryInventory = findCategoryInventoryByIdOrThrow(id);

        if (!categoryInventory.getName().equalsIgnoreCase(request.getName()) && categoryInventoryRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("El nombre '" + request.getName() + "' ya está en uso por otra categoría de inventario");
        }

        categoryInventory.setName(request.getName());
        categoryInventory.setDescription(request.getDescription());

        return categoryInventoryMapper.toResponse(categoryInventoryRepository.save(categoryInventory));
    }

    @Override
    @Transactional
    public void activateCategoryInventory(Integer id) {
        CategoryInventory categoryInventory = findCategoryInventoryByIdOrThrow(id);
        categoryInventory.setStatus(true);
        categoryInventoryRepository.save(categoryInventory);
    }

    @Override
    @Transactional
    public void deactivateCategoryInventory(Integer id) {
        CategoryInventory categoryInventory = findCategoryInventoryByIdOrThrow(id);
        categoryInventory.setStatus(false);
        categoryInventoryRepository.save(categoryInventory);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Integer id) {
        return categoryInventoryRepository.existsById(id);
    }

    @Override
    @Transactional
    public void deleteCategoryInventory(Integer id) {
        CategoryInventory category = findCategoryInventoryByIdOrThrow(id);
        if (productInventoryRepository.existsByCategoryInventory_Id(id)) {
            throw new BusinessLogicException(
                "No se puede eliminar la categoría '" + category.getName() + "' porque tiene insumos asignados. Reasignarlos primero.");
        }
        categoryInventoryRepository.delete(category);
    }

    private CategoryInventory findCategoryInventoryByIdOrThrow(Integer id) {
        return categoryInventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría de inventario no encontrada con id: " + id));
    }
}