package com.kantus.kantusbackend.cashbox.repository;

import com.kantus.kantusbackend.cashbox.entity.CashBox;
import com.kantus.kantusbackend.cashbox.enums.CashBoxStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface CashBoxRepository extends JpaRepository<CashBox, Integer> {
    boolean existsByNameAndStatus(String name, CashBoxStatus status);

    boolean existsByEmployeeIdAndStatus(Long employeeId, CashBoxStatus status);

    Optional<CashBox> findFirstByEmployeeIdOrderByOpeningTimeDesc(Long employeeId);

    /** Devuelve la caja abierta más reciente (útil para delivery donde no hay caja propia). */
    Optional<CashBox> findFirstByStatusOrderByOpeningTimeDesc(CashBoxStatus status);

    Page<CashBox> findByEmployeeId(Long employeeId, Pageable pageable);

    @Query("SELECT c FROM CashBox c " +
            "WHERE (:name IS NULL OR LOWER(CAST(c.name AS text)) LIKE LOWER(CONCAT('%', CAST(:name AS text), '%'))) " +
            "AND (:status IS NULL OR c.status = :status) " +
            "AND (cast(:startDate as timestamp) IS NULL OR c.openingTime >= :startDate) " +
            "AND (cast(:endDate as timestamp) IS NULL OR c.openingTime <= :endDate)")
    Page<CashBox> findCashBoxesWithFilters(
            @Param("name") String name,
            @Param("status") CashBoxStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );
}
