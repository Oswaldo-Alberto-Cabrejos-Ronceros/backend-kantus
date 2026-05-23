package com.kantus.kantusbackend.product.service;

import com.kantus.kantusbackend.category.entity.Category;
import com.kantus.kantusbackend.category.service.ICategoryService;
import com.kantus.kantusbackend.config.exception.DuplicateResourceException;
import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import com.kantus.kantusbackend.order.enums.OrderStatus;
import com.kantus.kantusbackend.product.dto.ProductRequest;
import com.kantus.kantusbackend.product.dto.ProductResponse;
import com.kantus.kantusbackend.product.dto.ProductTopDto;
import com.kantus.kantusbackend.product.entity.Product;
import com.kantus.kantusbackend.product.mapper.ProductMapper;
import com.kantus.kantusbackend.product.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductServiceImpl implements IProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final ICategoryService categoryService;
    private final com.kantus.kantusbackend.order.repository.OrderRepository orderRepository;

    @Autowired
    public ProductServiceImpl(ProductRepository productRepository, ProductMapper productMapper, ICategoryService categoryService, com.kantus.kantusbackend.order.repository.OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.categoryService = categoryService;
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Integer id) {
        return productRepository.findProductResponseById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAllProductResponse();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByCategory(Integer categoryId) {
        // Validamos que la categoría exista antes de buscar (opcional, pero buena práctica)
        categoryService.getCategoryById(categoryId);
        return productRepository.findProductsByCategoryId(categoryId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(String name, Boolean status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return productRepository.findProductsWithFilters(name, status, pageable);
    }

    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        if (productRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Ya existe un producto con el nombre: " + request.getName());
        }

        categoryService.getCategoryById(request.getCategoryId());

        Product product = productMapper.toEntity(request);

        Category categoryRef = new Category();
        categoryRef.setId(request.getCategoryId());
        product.setCategory(categoryRef);

        product.setStatus(true);

        return productMapper.toResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Integer id, ProductRequest request) {
        Product product = findProductByIdOrThrow(id);

        if (!product.getName().equalsIgnoreCase(request.getName()) && productRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("El nombre '" + request.getName() + "' ya está en uso por otro producto");
        }

        categoryService.getCategoryById(request.getCategoryId());

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());

        Category categoryRef = new Category();
        categoryRef.setId(request.getCategoryId());
        product.setCategory(categoryRef);

        return productMapper.toResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public void activateProduct(Integer id) {
        Product product = findProductByIdOrThrow(id);
        product.setStatus(true);
        productRepository.save(product);
    }

    @Override
    @Transactional
    public void deactivateProduct(Integer id) {
        Product product = findProductByIdOrThrow(id);
        product.setStatus(false);
        productRepository.save(product);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Integer id) {
        return productRepository.existsById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Product getProductEntityById(Integer id) {
        return findProductByIdOrThrow(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductTopDto> getTopProducts(Integer limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return orderRepository.findTopProducts(OrderStatus.ENTREGADO, pageable);
    }

    private Product findProductByIdOrThrow(Integer id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));
    }
}
