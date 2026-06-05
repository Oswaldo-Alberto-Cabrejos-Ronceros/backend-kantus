package com.kantus.kantusbackend.sale.repository;

import com.kantus.kantusbackend.sale.entity.Sale;
import com.kantus.kantusbackend.sale.enums.PaymentMethod;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface SaleRepository extends JpaRepository<Sale, Integer> {

    @Query("SELECT s FROM Sale s " +
            "WHERE (:paymentMethod IS NULL OR s.paymentMethod = :paymentMethod) " +
            "AND (cast(:startDate as timestamp) IS NULL OR s.date >= :startDate) " +
            "AND (cast(:endDate as timestamp) IS NULL OR s.date <= :endDate) " +
            "AND (cast(:code as string) IS NULL OR LOWER(s.code) LIKE LOWER(CONCAT('%', cast(:code as string), '%')))")
    Page<Sale> findSalesWithFilters(
            @Param("paymentMethod") PaymentMethod paymentMethod,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("code") String code,
            Pageable pageable
    );

    Page<Sale> findAllByOrderByDateDesc(Pageable pageable);

    @Query("SELECT COALESCE(SUM(s.amount), 0) FROM Sale s WHERE s.date >= :start AND s.date <= :end")
    java.math.BigDecimal sumTotalByDateRange(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(s) FROM Sale s WHERE s.date >= :start AND s.date <= :end")
    Long countByDateRange(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    /** Ventas agrupadas por día para el gráfico */
    @Query("SELECT CAST(s.date AS date) AS fecha, COALESCE(SUM(s.amount), 0) AS total " +
           "FROM Sale s WHERE s.date >= :start AND s.date <= :end " +
           "GROUP BY CAST(s.date AS date) ORDER BY CAST(s.date AS date)")
    java.util.List<Object[]> sumByDay(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);
}
