package com.kantus.kantusbackend.productInventory.service;

import com.kantus.kantusbackend.categoryInventory.entity.CategoryInventory;
import com.kantus.kantusbackend.categoryInventory.service.ICategoryInventoryService;
import com.kantus.kantusbackend.config.exception.DuplicateResourceException;
import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import com.kantus.kantusbackend.productInventory.dto.ProductInventoryRequest;
import com.kantus.kantusbackend.productInventory.dto.ProductInventoryResponse;
import com.kantus.kantusbackend.productInventory.entity.ProductInventory;
import com.kantus.kantusbackend.productInventory.mapper.ProductInventoryMapper;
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
public class ProductInventoryServiceImpl implements IProductInventoryService {

    private final ProductInventoryRepository productInventoryRepository;
    private final ProductInventoryMapper productInventoryMapper;
    private final ICategoryInventoryService categoryInventoryService;

    @Autowired
    public ProductInventoryServiceImpl(ProductInventoryRepository productInventoryRepository, ProductInventoryMapper productInventoryMapper, ICategoryInventoryService categoryInventoryService) {
        this.productInventoryRepository = productInventoryRepository;
        this.productInventoryMapper = productInventoryMapper;
        this.categoryInventoryService = categoryInventoryService;
    }

    @Override
    @Transactional(readOnly = true)
    public ProductInventoryResponse getProductInventoryById(Integer id) {
        return productInventoryRepository.findProductInventoryResponseById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto de inventario no encontrado con id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductInventoryResponse> getAllProductsInventory() {
        return productInventoryRepository.findAllProductInventoryResponse();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductInventoryResponse> getProductsInventoryByCategory(Integer categoryId) {
        categoryInventoryService.getCategoryInventoryById(categoryId);
        return productInventoryRepository.findProductsInventoryByCategoryId(categoryId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductInventoryResponse> searchProductsInventory(String name, Boolean status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return productInventoryRepository.findProductsInventoryWithFilters(name, status, pageable);
    }

    @Override
    @Transactional
    public ProductInventoryResponse createProductInventory(ProductInventoryRequest request) {
        if (productInventoryRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Ya existe un producto de inventario con el nombre: " + request.getName());
        }

        categoryInventoryService.getCategoryInventoryById(request.getCategoryId());

        ProductInventory product = productInventoryMapper.toEntity(request);

        CategoryInventory categoryRef = new CategoryInventory();
        categoryRef.setId(request.getCategoryId());
        product.setCategoryInventory(categoryRef);

        product.setStatus(true);

        return productInventoryMapper.toResponse(productInventoryRepository.save(product));
    }

    @Override
    @Transactional
    public ProductInventoryResponse updateProductInventory(Integer id, ProductInventoryRequest request) {
        ProductInventory product = findProductInventoryByIdOrThrow(id);

        if (!product.getName().equalsIgnoreCase(request.getName()) && productInventoryRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("El nombre '" + request.getName() + "' ya está en uso por otro producto de inventario");
        }

        categoryInventoryService.getCategoryInventoryById(request.getCategoryId());

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setUnitary(request.getUnitary());

        CategoryInventory categoryRef = new CategoryInventory();
        categoryRef.setId(request.getCategoryId());
        product.setCategoryInventory(categoryRef);

        return productInventoryMapper.toResponse(productInventoryRepository.save(product));
    }

    @Override
    @Transactional
    public void activateProductInventory(Integer id) {
        ProductInventory product = findProductInventoryByIdOrThrow(id);
        product.setStatus(true);
        productInventoryRepository.save(product);
    }

    @Override
    @Transactional
    public void deactivateProductInventory(Integer id) {
        ProductInventory product = findProductInventoryByIdOrThrow(id);
        product.setStatus(false);
        productInventoryRepository.save(product);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Integer id) {
        return productInventoryRepository.existsById(id);
    }

    private ProductInventory findProductInventoryByIdOrThrow(Integer id) {
        return productInventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto de inventario no encontrado con id: " + id));
    }
}