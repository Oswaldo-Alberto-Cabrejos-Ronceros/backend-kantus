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
}
