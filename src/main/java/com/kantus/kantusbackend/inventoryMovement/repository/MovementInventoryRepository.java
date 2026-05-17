package com.kantus.kantusbackend.inventoryMovement.repository;

import com.kantus.kantusbackend.inventoryMovement.entity.MovementInventory;
import com.kantus.kantusbackend.inventoryMovement.enums.MovementTypeInventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface MovementInventoryRepository extends JpaRepository<MovementInventory, Integer> {

    @Query("SELECT m FROM MovementInventory m " +
            "WHERE (:productId IS NULL OR m.productInventory.id = :productId) " +
            "AND (:tipo IS NULL OR m.tipo = :tipo) " +
            "AND (cast(:startDate as timestamp) IS NULL OR m.fecha >= :startDate) " +
            "AND (cast(:endDate as timestamp) IS NULL OR m.fecha <= :endDate)")
    Page<MovementInventory> findMovementsWithFilters(
            @Param("productId") Integer productId,
            @Param("tipo") MovementTypeInventory tipo,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );
}
