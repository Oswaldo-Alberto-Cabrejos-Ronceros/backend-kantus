package com.kantus.kantusbackend.productInventory.repository;

import com.kantus.kantusbackend.productInventory.entity.ProductInventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ProductInventoryRepository extends JpaRepository<ProductInventory, Integer> {
    boolean existsByName(String name);
    boolean existsById(Integer id);
    boolean existsByCategoryInventory_Id(Integer categoryId);
    boolean existsBySupplier_Id(Integer supplierId);

    @Query("SELECT p FROM ProductInventory p LEFT JOIN FETCH p.categoryInventory LEFT JOIN FETCH p.supplier WHERE p.id = :id")
    ProductInventory findProductInventoryWithRelationsById(@Param("id") Integer id);

    @Query("SELECT p FROM ProductInventory p LEFT JOIN FETCH p.categoryInventory LEFT JOIN FETCH p.supplier ORDER BY p.name")
    List<ProductInventory> findAllWithRelations();

    @Query("SELECT p FROM ProductInventory p LEFT JOIN FETCH p.categoryInventory LEFT JOIN FETCH p.supplier WHERE p.categoryInventory.id = :categoryId ORDER BY p.name")
    List<ProductInventory> findByCategory(@Param("categoryId") Integer categoryId);

    @Query("SELECT p FROM ProductInventory p LEFT JOIN FETCH p.categoryInventory LEFT JOIN FETCH p.supplier " +
            "WHERE (:name IS NULL OR LOWER(CAST(p.name AS text)) LIKE LOWER(CONCAT('%', CAST(:name AS text), '%'))) " +
            "AND (:status IS NULL OR p.status = :status)")
    Page<ProductInventory> findWithFilters(
            @Param("name") String name,
            @Param("status") Boolean status,
            Pageable pageable
    );

    // Alertas: bajo stock
    @Query("SELECT p FROM ProductInventory p LEFT JOIN FETCH p.categoryInventory LEFT JOIN FETCH p.supplier " +
            "WHERE p.status = true AND p.cantidad <= p.stockMinimo ORDER BY p.cantidad ASC")
    List<ProductInventory> findLowStock();

    // Alertas: próximos a vencer
    @Query("SELECT p FROM ProductInventory p LEFT JOIN FETCH p.categoryInventory LEFT JOIN FETCH p.supplier " +
            "WHERE p.status = true AND p.fechaVencimiento IS NOT NULL AND p.fechaVencimiento <= :limitDate AND p.fechaVencimiento >= :today ORDER BY p.fechaVencimiento ASC")
    List<ProductInventory> findExpiringSoon(@Param("today") LocalDate today, @Param("limitDate") LocalDate limitDate);

    // Productos ya vencidos
    @Query("SELECT p FROM ProductInventory p LEFT JOIN FETCH p.categoryInventory LEFT JOIN FETCH p.supplier " +
            "WHERE p.status = true AND p.fechaVencimiento IS NOT NULL AND p.fechaVencimiento < :today ORDER BY p.fechaVencimiento ASC")
    List<ProductInventory> findExpired(@Param("today") LocalDate today);
}
