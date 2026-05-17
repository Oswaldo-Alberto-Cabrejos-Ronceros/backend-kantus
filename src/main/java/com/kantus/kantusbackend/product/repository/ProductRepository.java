package com.kantus.kantusbackend.product.repository;

import com.kantus.kantusbackend.product.dto.ProductResponse;
import com.kantus.kantusbackend.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Integer> {
    boolean existsByName(String name);
    boolean existsById(Integer id);

    @Query("SELECT new com.kantus.kantusbackend.product.dto.ProductResponse(p.id, p.name, p.description, p.price, p.category.id, p.category.name, p.status, p.imageUrl) FROM Product p WHERE p.id = :id")
    Optional<ProductResponse> findProductResponseById(@Param("id") Integer id);

    @Query("SELECT new com.kantus.kantusbackend.product.dto.ProductResponse(p.id, p.name, p.description, p.price, p.category.id, p.category.name, p.status, p.imageUrl) FROM Product p")
    List<ProductResponse> findAllProductResponse();

    @Query("SELECT new com.kantus.kantusbackend.product.dto.ProductResponse(p.id, p.name, p.description, p.price, p.category.id, p.category.name, p.status, p.imageUrl) FROM Product p WHERE p.category.id = :categoryId")
    List<ProductResponse> findProductsByCategoryId(@Param("categoryId") Integer categoryId);

    @Query("SELECT new com.kantus.kantusbackend.product.dto.ProductResponse(p.id, p.name, p.description, p.price, p.category.id, p.category.name, p.status, p.imageUrl) " +
            "FROM Product p " +
            "WHERE (:name IS NULL OR LOWER(CAST(p.name AS text)) LIKE LOWER(CONCAT('%', CAST(:name AS text), '%'))) " +
            "AND (:status IS NULL OR p.status = :status)")
    Page<ProductResponse> findProductsWithFilters(
            @Param("name") String name,
            @Param("status") Boolean status,
            Pageable pageable
    );
}