package com.kantus.kantusbackend.productInventory.service;

import com.kantus.kantusbackend.productInventory.dto.ProductInventoryRequest;
import com.kantus.kantusbackend.productInventory.dto.ProductInventoryResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IProductInventoryService {
    ProductInventoryResponse getProductInventoryById(Integer id);
    List<ProductInventoryResponse> getAllProductsInventory();
    List<ProductInventoryResponse> getProductsInventoryByCategory(Integer categoryId);
    Page<ProductInventoryResponse> searchProductsInventory(String name, Boolean status, int page, int size);
    ProductInventoryResponse createProductInventory(ProductInventoryRequest request);
    ProductInventoryResponse updateProductInventory(Integer id, ProductInventoryRequest request);
    void activateProductInventory(Integer id);
    void deactivateProductInventory(Integer id);
    void deleteProductInventory(Integer id);
    boolean existsById(Integer id);
    List<ProductInventoryResponse> getLowStockProducts();
    List<ProductInventoryResponse> getExpiringSoonProducts(int days);
    List<ProductInventoryResponse> getExpiredProducts();
}
