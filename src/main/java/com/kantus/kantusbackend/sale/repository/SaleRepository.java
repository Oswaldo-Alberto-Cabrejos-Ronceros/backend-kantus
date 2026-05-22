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
            "WHERE (:metodo IS NULL OR s.metodo = :metodo) " +
            "AND (cast(:startDate as timestamp) IS NULL OR s.fecha >= :startDate) " +
            "AND (cast(:endDate as timestamp) IS NULL OR s.fecha <= :endDate) " +
            "AND (cast(:codigo as string) IS NULL OR LOWER(s.codigo) LIKE LOWER(CONCAT('%', cast(:codigo as string), '%')))")
    Page<Sale> findSalesWithFilters(
            @Param("metodo") PaymentMethod metodo,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("codigo") String codigo,
            Pageable pageable
    );

    Page<Sale> findAllByOrderByFechaDesc(Pageable pageable);
}
