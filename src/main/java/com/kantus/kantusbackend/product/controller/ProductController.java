package com.kantus.kantusbackend.product.controller;

import com.kantus.kantusbackend.product.dto.ProductRequest;
import com.kantus.kantusbackend.product.dto.ProductResponse;
import com.kantus.kantusbackend.product.dto.ProductTopDto;
import com.kantus.kantusbackend.product.service.IProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Future: /api/v1/products
@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private IProductService productService;

    @GetMapping
    public List<ProductResponse> getAllProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/top")
    public List<ProductTopDto> getTopProducts(
            @RequestParam(defaultValue = "10") Integer limit) {
        return productService.getTopProducts(limit);
    }

    @GetMapping("/search")
    public Page<ProductResponse> searchProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return productService.searchProducts(name, status, page, size);
    }

    @GetMapping("/{id}")
    public ProductResponse getProductById(@PathVariable Integer id) {
        return productService.getProductById(id);
    }

    // Nuevo endpoint para listar productos por ID de categoría
    @GetMapping("/category/{categoryId}")
    public List<ProductResponse> getProductsByCategory(@PathVariable Integer categoryId) {
        return productService.getProductsByCategory(categoryId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@Valid @RequestBody ProductRequest request) {
        return productService.createProduct(request);
    }

    @PutMapping("/{id}")
    public ProductResponse updateProduct(@PathVariable Integer id, @Valid @RequestBody ProductRequest request) {
        return productService.updateProduct(id, request);
    }

    @PatchMapping("/{id}/activate")
    public void activateProduct(@PathVariable Integer id) {
        productService.activateProduct(id);
    }

    @PatchMapping("/{id}/deactivate")
    public void deactivateProduct(@PathVariable Integer id) {
        productService.deactivateProduct(id);
    }
}