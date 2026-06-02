package com.kantus.kantusbackend.productInventory.controller;

import com.kantus.kantusbackend.productInventory.dto.ProductInventoryRequest;
import com.kantus.kantusbackend.productInventory.dto.ProductInventoryResponse;
import com.kantus.kantusbackend.productInventory.service.IProductInventoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products-inventory")
public class ProductInventoryController {

    @Autowired
    private IProductInventoryService productInventoryService;

    @GetMapping
    public List<ProductInventoryResponse> getAllProductsInventory() {
        return productInventoryService.getAllProductsInventory();
    }

    @GetMapping("/search")
    public Page<ProductInventoryResponse> searchProductsInventory(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return productInventoryService.searchProductsInventory(name, status, page, size);
    }

    @GetMapping("/{id}")
    public ProductInventoryResponse getProductInventoryById(@PathVariable Integer id) {
        return productInventoryService.getProductInventoryById(id);
    }

    @GetMapping("/category/{categoryId}")
    public List<ProductInventoryResponse> getProductsInventoryByCategory(@PathVariable Integer categoryId) {
        return productInventoryService.getProductsInventoryByCategory(categoryId);
    }

    // ===== ALERTAS =====

    @GetMapping("/alerts/low-stock")
    public List<ProductInventoryResponse> getLowStockProducts() {
        return productInventoryService.getLowStockProducts();
    }

    @GetMapping("/alerts/expiring")
    public List<ProductInventoryResponse> getExpiringSoonProducts(
            @RequestParam(defaultValue = "7") int days) {
        return productInventoryService.getExpiringSoonProducts(days);
    }

    @GetMapping("/alerts/expired")
    public List<ProductInventoryResponse> getExpiredProducts() {
        return productInventoryService.getExpiredProducts();
    }

    // ===== CRUD =====

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductInventoryResponse createProductInventory(@Valid @RequestBody ProductInventoryRequest request) {
        return productInventoryService.createProductInventory(request);
    }

    @PutMapping("/{id}")
    public ProductInventoryResponse updateProductInventory(@PathVariable Integer id, @Valid @RequestBody ProductInventoryRequest request) {
        return productInventoryService.updateProductInventory(id, request);
    }

    @PatchMapping("/{id}/activate")
    public void activateProductInventory(@PathVariable Integer id) {
        productInventoryService.activateProductInventory(id);
    }

    @PatchMapping("/{id}/deactivate")
    public void deactivateProductInventory(@PathVariable Integer id) {
        productInventoryService.deactivateProductInventory(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProductInventory(@PathVariable Integer id) {
        productInventoryService.deleteProductInventory(id);
    }
}
