package com.kantus.kantusbackend.inventoryMovement.repository;

import com.kantus.kantusbackend.inventoryMovement.entity.MovementInventory;
import com.kantus.kantusbackend.inventoryMovement.enums.MovementTypeInventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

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

    // Reportes: movimientos en rango de fechas
    @Query("SELECT m FROM MovementInventory m LEFT JOIN FETCH m.productInventory " +
            "WHERE m.fecha >= :startDate AND m.fecha <= :endDate ORDER BY m.fecha DESC")
    List<MovementInventory> findByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    // Conteo de entradas en rango
    @Query("SELECT COUNT(m) FROM MovementInventory m WHERE m.tipo = 'ENTRADA' AND m.fecha >= :startDate AND m.fecha <= :endDate")
    Integer countEntradasInRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Conteo de salidas en rango
    @Query("SELECT COUNT(m) FROM MovementInventory m WHERE m.tipo = 'SALIDA' AND m.fecha >= :startDate AND m.fecha <= :endDate")
    Integer countSalidasInRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Suma de cantidades de entradas
    @Query("SELECT COALESCE(SUM(m.cantidad), 0) FROM MovementInventory m WHERE m.tipo = 'ENTRADA' AND m.fecha >= :startDate AND m.fecha <= :endDate")
    Integer sumCantidadEntradasInRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Suma de cantidades de salidas
    @Query("SELECT COALESCE(SUM(m.cantidad), 0) FROM MovementInventory m WHERE m.tipo = 'SALIDA' AND m.fecha >= :startDate AND m.fecha <= :endDate")
    Integer sumCantidadSalidasInRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
