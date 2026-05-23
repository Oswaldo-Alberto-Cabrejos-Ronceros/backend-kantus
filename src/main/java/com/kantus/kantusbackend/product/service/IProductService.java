package com.kantus.kantusbackend.product.service;

import com.kantus.kantusbackend.product.dto.ProductRequest;
import com.kantus.kantusbackend.product.dto.ProductResponse;
import com.kantus.kantusbackend.product.dto.ProductTopDto;
import com.kantus.kantusbackend.product.entity.Product;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IProductService {
    ProductResponse getProductById(Integer id);
    Product getProductEntityById(Integer id);
    List<ProductResponse> getAllProducts();
    List<ProductResponse> getProductsByCategory(Integer categoryId); // Nuevo método
    Page<ProductResponse> searchProducts(String name, Boolean status, int page, int size);
    ProductResponse createProduct(ProductRequest request);
    ProductResponse updateProduct(Integer id, ProductRequest request);
    void activateProduct(Integer id);
    void deactivateProduct(Integer id);
    boolean existsById(Integer id);
    List<ProductTopDto> getTopProducts(Integer limit);
}
