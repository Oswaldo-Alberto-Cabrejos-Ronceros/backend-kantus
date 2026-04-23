package com.kantus.kantusbackend.category.service;

import com.kantus.kantusbackend.category.dto.CategoryRequest;
import com.kantus.kantusbackend.category.dto.CategoryResponse;
import com.kantus.kantusbackend.category.entity.Category;
import com.kantus.kantusbackend.category.mapper.CategoryMapper;
import com.kantus.kantusbackend.category.repository.CategoryRepository;
import com.kantus.kantusbackend.config.exception.DuplicateResourceException;
import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryServiceImpl implements ICategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Autowired
    public CategoryServiceImpl(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Integer id) {
        return categoryRepository.findCategoryResponseById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAllCategoryResponse();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoryResponse> searchCategories(String name, Boolean status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return categoryRepository.findCategoriesWithFilters(name, status, pageable);
    }

    @Override
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        if (categoryRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Ya existe una categoría con el nombre: " + request.getName());
        }

        Category category = categoryMapper.toEntity(request);
        category.setStatus(true); // activate by default

        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(Integer id, CategoryRequest request) {
        Category category = findCategoryByIdOrThrow(id);

        // Validar que si el nombre cambia, no colisione con uno existente
        if (!category.getName().equalsIgnoreCase(request.getName()) && categoryRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("El nombre '" + request.getName() + "' ya está en uso por otra categoría");
        }

        category.setName(request.getName());
        category.setDescription(request.getDescription());

        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public void activateCategory(Integer id) {
        Category category = findCategoryByIdOrThrow(id);
        category.setStatus(true);
        categoryRepository.save(category);
    }

    @Override
    @Transactional
    public void deactivateCategory(Integer id) {
        Category category = findCategoryByIdOrThrow(id);
        category.setStatus(false);
        categoryRepository.save(category);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Integer id) {
        return categoryRepository.existsById(id);
    }

    private Category findCategoryByIdOrThrow(Integer id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con id: " + id));
    }
}