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

    @Query("SELECT new com.kantus.kantusbackend.supplier.dto.SupplierResponse(s.id, s.nombre, s.ruc, s.contacto, s.email, s.telefono, s.estado) FROM Supplier s WHERE s.id = :id")
    Optional<SupplierResponse> findSupplierResponseById(@Param("id") Integer id);

    @Query("SELECT new com.kantus.kantusbackend.supplier.dto.SupplierResponse(s.id, s.nombre, s.ruc, s.contacto, s.email, s.telefono, s.estado) FROM Supplier s")
    List<SupplierResponse> findAllSupplierResponse();

    @Query("SELECT new com.kantus.kantusbackend.supplier.dto.SupplierResponse(s.id, s.nombre, s.ruc, s.contacto, s.email, s.telefono, s.estado) " +
            "FROM Supplier s " +
            "WHERE (:nombre IS NULL OR LOWER(CAST(s.nombre AS text)) LIKE LOWER(CONCAT('%', CAST(:nombre AS text), '%'))) " +
            "AND (:estado IS NULL OR s.estado = :estado)")
    Page<SupplierResponse> findSuppliersWithFilters(
            @Param("nombre") String nombre,
            @Param("estado") Boolean estado,
            Pageable pageable
    );
}
