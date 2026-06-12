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
import com.kantus.kantusbackend.promotion.dto.PromotionResponse;
import com.kantus.kantusbackend.promotion.mapper.PromotionMapper;
import com.kantus.kantusbackend.promotion.repository.PromotionRepository;
import com.kantus.kantusbackend.recipe.repository.RecipeItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements IProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final ICategoryService categoryService;
    private final com.kantus.kantusbackend.order.repository.OrderRepository orderRepository;
    private final PromotionRepository promotionRepository;
    private final PromotionMapper promotionMapper;
    private final RecipeItemRepository recipeItemRepository;

    @Autowired
    public ProductServiceImpl(ProductRepository productRepository, ProductMapper productMapper, ICategoryService categoryService, com.kantus.kantusbackend.order.repository.OrderRepository orderRepository, PromotionRepository promotionRepository, PromotionMapper promotionMapper, RecipeItemRepository recipeItemRepository) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.categoryService = categoryService;
        this.orderRepository = orderRepository;
        this.promotionRepository = promotionRepository;
        this.promotionMapper = promotionMapper;
        this.recipeItemRepository = recipeItemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Integer id) {
        ProductResponse response = productRepository.findProductResponseById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));
        enrichWithPromotion(response);
        markAvailability(List.of(response));
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        List<ProductResponse> products = productRepository.findAllProductResponse();
        enrichWithPromotions(products);
        markAvailability(products);
        return products;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByCategory(Integer categoryId) {
        // Validamos que la categoría exista antes de buscar (opcional, pero buena práctica)
        categoryService.getCategoryById(categoryId);
        List<ProductResponse> products = productRepository.findProductsByCategoryId(categoryId);
        enrichWithPromotions(products);
        markAvailability(products);
        return products;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(String name, Boolean status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<ProductResponse> products = productRepository.findProductsWithFilters(name, status, pageable);
        enrichWithPromotions(products.getContent());
        markAvailability(products.getContent());
        return products;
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
        // Solo actualizar imageUrl si se envía un valor (null = no cambiar, "" = eliminar)
        if (request.getImageUrl() != null) {
            product.setImageUrl(request.getImageUrl().isBlank() ? null : request.getImageUrl());
        }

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

    /** Asigna la oferta activa (si existe) a un único producto. */
    private void enrichWithPromotion(ProductResponse response) {
        promotionRepository.findByProductIdAndStatusTrue(response.getId())
                .ifPresent(promotion -> response.setPromotion(promotionMapper.toResponse(promotion)));
    }

    /**
     * Asigna las ofertas activas a una lista de productos con una sola consulta
     * (evita el problema N+1 al listar el catálogo).
     */
    private void enrichWithPromotions(List<ProductResponse> responses) {
        if (responses.isEmpty()) {
            return;
        }
        List<Integer> productIds = responses.stream()
                .map(ProductResponse::getId)
                .toList();

        Map<Integer, PromotionResponse> promotionsByProductId = promotionRepository
                .findByProductIdInAndStatusTrue(productIds).stream()
                .collect(Collectors.toMap(
                        promotion -> promotion.getProduct().getId(),
                        promotionMapper::toResponse,
                        (existing, ignored) -> existing));

        responses.forEach(response ->
                response.setPromotion(promotionsByProductId.get(response.getId())));
    }

    /**
     * Marca como no disponibles los productos cuya receta tiene algún ingrediente
     * por debajo de su stock mínimo (una sola consulta para toda la lista).
     * Los productos sin receta quedan siempre disponibles.
     */
    private void markAvailability(List<ProductResponse> responses) {
        if (responses.isEmpty()) {
            return;
        }
        Set<Integer> lowStockProductIds =
                new HashSet<>(recipeItemRepository.findProductIdsWithIngredientBelowMinStock());
        responses.forEach(response ->
                response.setAvailable(!lowStockProductIds.contains(response.getId())));
    }
}
