package com.kantus.kantusbackend.inventoryMovement.repository;

import com.kantus.kantusbackend.inventoryMovement.entity.MovementInventory;
import com.kantus.kantusbackend.inventoryMovement.enums.MovementTypeInventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface MovementInventoryRepository extends JpaRepository<MovementInventory, Integer> {

    boolean existsByProductInventory_Id(Integer productId);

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

    @Query("SELECT m FROM MovementInventory m LEFT JOIN FETCH m.productInventory " +
            "WHERE m.fecha >= :startDate AND m.fecha <= :endDate ORDER BY m.fecha DESC")
    List<MovementInventory> findByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    // Conteo de entradas en rango
    @Query("SELECT COUNT(m) FROM MovementInventory m WHERE m.tipo = com.kantus.kantusbackend.inventoryMovement.enums.MovementTypeInventory.ENTRADA AND m.fecha >= :startDate AND m.fecha <= :endDate")
    Integer countEntradasInRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Conteo de todas las salidas en rango (SALIDA + SALIDA_VENTA + MERMA)
    @Query("SELECT COUNT(m) FROM MovementInventory m WHERE m.tipo <> com.kantus.kantusbackend.inventoryMovement.enums.MovementTypeInventory.ENTRADA AND m.fecha >= :startDate AND m.fecha <= :endDate")
    Integer countSalidasInRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Suma de cantidades de entradas — BigDecimal
    @Query("SELECT COALESCE(SUM(m.cantidad), 0) FROM MovementInventory m WHERE m.tipo = com.kantus.kantusbackend.inventoryMovement.enums.MovementTypeInventory.ENTRADA AND m.fecha >= :startDate AND m.fecha <= :endDate")
    BigDecimal sumCantidadEntradasInRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Suma de cantidades de salidas — BigDecimal (incluye SALIDA, SALIDA_VENTA, MERMA)
    @Query("SELECT COALESCE(SUM(m.cantidad), 0) FROM MovementInventory m WHERE m.tipo <> com.kantus.kantusbackend.inventoryMovement.enums.MovementTypeInventory.ENTRADA AND m.fecha >= :startDate AND m.fecha <= :endDate")
    BigDecimal sumCantidadSalidasInRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Conteo y suma de mermas
    @Query("SELECT COUNT(m) FROM MovementInventory m WHERE m.tipo = com.kantus.kantusbackend.inventoryMovement.enums.MovementTypeInventory.MERMA AND m.fecha >= :startDate AND m.fecha <= :endDate")
    Integer countMermasInRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COALESCE(SUM(m.cantidad), 0) FROM MovementInventory m WHERE m.tipo = com.kantus.kantusbackend.inventoryMovement.enums.MovementTypeInventory.MERMA AND m.fecha >= :startDate AND m.fecha <= :endDate")
    BigDecimal sumCantidadMermasInRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
