package com.kantus.kantusbackend.supplier.repository;

import com.kantus.kantusbackend.supplier.dto.SupplierResponse;
import com.kantus.kantusbackend.supplier.entity.Supplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SupplierRepository extends JpaRepository<Supplier, Integer> {
    boolean existsByRuc(String ruc);

    @Query("SELECT new com.kantus.kantusbackend.supplier.dto.SupplierResponse(s.id, s.name, s.ruc, s.contact, s.email, s.phone, s.status) FROM Supplier s WHERE s.id = :id")
    Optional<SupplierResponse> findSupplierResponseById(@Param("id") Integer id);

    @Query("SELECT new com.kantus.kantusbackend.supplier.dto.SupplierResponse(s.id, s.name, s.ruc, s.contact, s.email, s.phone, s.status) FROM Supplier s")
    List<SupplierResponse> findAllSupplierResponse();

    @Query("SELECT new com.kantus.kantusbackend.supplier.dto.SupplierResponse(s.id, s.name, s.ruc, s.contact, s.email, s.phone, s.status) " +
            "FROM Supplier s " +
            "WHERE (:name IS NULL OR LOWER(CAST(s.name AS text)) LIKE LOWER(CONCAT('%', CAST(:name AS text), '%'))) " +
            "AND (:status IS NULL OR s.status = :status)")
    Page<SupplierResponse> findSuppliersWithFilters(
            @Param("name") String name,
            @Param("status") Boolean status,
            Pageable pageable
    );
}
