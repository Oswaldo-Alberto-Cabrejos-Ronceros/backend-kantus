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
import com.kantus.kantusbackend.supplier.entity.Supplier;
import com.kantus.kantusbackend.supplier.repository.SupplierRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductInventoryServiceImpl implements IProductInventoryService {

    private final ProductInventoryRepository productInventoryRepository;
    private final ProductInventoryMapper productInventoryMapper;
    private final ICategoryInventoryService categoryInventoryService;
    private final SupplierRepository supplierRepository;

    @Autowired
    public ProductInventoryServiceImpl(ProductInventoryRepository productInventoryRepository,
                                       ProductInventoryMapper productInventoryMapper,
                                       ICategoryInventoryService categoryInventoryService,
                                       SupplierRepository supplierRepository) {
        this.productInventoryRepository = productInventoryRepository;
        this.productInventoryMapper = productInventoryMapper;
        this.categoryInventoryService = categoryInventoryService;
        this.supplierRepository = supplierRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ProductInventoryResponse getProductInventoryById(Integer id) {
        ProductInventory product = productInventoryRepository.findProductInventoryWithRelationsById(id);
        if (product == null) {
            throw new ResourceNotFoundException("Producto de inventario no encontrado con id: " + id);
        }
        return productInventoryMapper.toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductInventoryResponse> getAllProductsInventory() {
        return productInventoryRepository.findAllWithRelations().stream()
                .map(productInventoryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductInventoryResponse> getProductsInventoryByCategory(Integer categoryId) {
        categoryInventoryService.getCategoryInventoryById(categoryId);
        return productInventoryRepository.findByCategory(categoryId).stream()
                .map(productInventoryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductInventoryResponse> searchProductsInventory(String name, Boolean status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return productInventoryRepository.findWithFilters(name, status, pageable)
                .map(productInventoryMapper::toResponse);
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

        if (request.getSupplierId() != null) {
            Supplier supplierRef = supplierRepository.findById(request.getSupplierId())
                    .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado con id: " + request.getSupplierId()));
            product.setSupplier(supplierRef);
        }

        product.setStatus(true);
        product.setCantidad(request.getCantidad());
        product.setStockMinimo(request.getStockMinimo());
        product.setFechaVencimiento(request.getFechaVencimiento());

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
        product.setStockMinimo(request.getStockMinimo());
        product.setFechaVencimiento(request.getFechaVencimiento());

        CategoryInventory categoryRef = new CategoryInventory();
        categoryRef.setId(request.getCategoryId());
        product.setCategoryInventory(categoryRef);

        if (request.getSupplierId() != null) {
            Supplier supplierRef = supplierRepository.findById(request.getSupplierId())
                    .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado con id: " + request.getSupplierId()));
            product.setSupplier(supplierRef);
        } else {
            product.setSupplier(null);
        }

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

    @Override
    @Transactional(readOnly = true)
    public List<ProductInventoryResponse> getLowStockProducts() {
        return productInventoryRepository.findLowStock().stream()
                .map(productInventoryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductInventoryResponse> getExpiringSoonProducts(int days) {
        LocalDate today = LocalDate.now();
        LocalDate limitDate = today.plusDays(days);
        return productInventoryRepository.findExpiringSoon(today, limitDate).stream()
                .map(productInventoryMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductInventoryResponse> getExpiredProducts() {
        return productInventoryRepository.findExpired(LocalDate.now()).stream()
                .map(productInventoryMapper::toResponse)
                .collect(Collectors.toList());
    }

    private ProductInventory findProductInventoryByIdOrThrow(Integer id) {
        return productInventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto de inventario no encontrado con id: " + id));
    }
}
