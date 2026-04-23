package com.kantus.kantusbackend.productInventory.repository;

import com.kantus.kantusbackend.productInventory.dto.ProductInventoryResponse;
import com.kantus.kantusbackend.productInventory.entity.ProductInventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductInventoryRepository extends JpaRepository<ProductInventory, Integer> {
    boolean existsByName(String name);
    boolean existsById(Integer id);

    @Query("SELECT new com.peruanojapones.peruanojapones.productinventory.dto.ProductInventoryResponse(p.id, p.name, p.description, p.categoryInventory.id, p.categoryInventory.name, p.status, p.unitary) FROM ProductInventory p WHERE p.id = :id")
    Optional<ProductInventoryResponse> findProductInventoryResponseById(@Param("id") Integer id);

    @Query("SELECT new com.peruanojapones.peruanojapones.productinventory.dto.ProductInventoryResponse(p.id, p.name, p.description, p.categoryInventory.id, p.categoryInventory.name, p.status, p.unitary) FROM ProductInventory p")
    List<ProductInventoryResponse> findAllProductInventoryResponse();

    @Query("SELECT new com.peruanojapones.peruanojapones.productinventory.dto.ProductInventoryResponse(p.id, p.name, p.description, p.categoryInventory.id, p.categoryInventory.name, p.status, p.unitary) FROM ProductInventory p WHERE p.categoryInventory.id = :categoryId")
    List<ProductInventoryResponse> findProductsInventoryByCategoryId(@Param("categoryId") Integer categoryId);

    @Query("SELECT new com.peruanojapones.peruanojapones.productinventory.dto.ProductInventoryResponse(p.id, p.name, p.description, p.categoryInventory.id, p.categoryInventory.name, p.status, p.unitary) " +
            "FROM ProductInventory p " +
            "WHERE (:name IS NULL OR LOWER(CAST(p.name AS text)) LIKE LOWER(CONCAT('%', CAST(:name AS text), '%'))) " +
            "AND (:status IS NULL OR p.status = :status)")
    Page<ProductInventoryResponse> findProductsInventoryWithFilters(
            @Param("name") String name,
            @Param("status") Boolean status,
            Pageable pageable
    );
}