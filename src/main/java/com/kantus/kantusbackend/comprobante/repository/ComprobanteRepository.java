package com.kantus.kantusbackend.comprobante.repository;

import com.kantus.kantusbackend.comprobante.entity.Comprobante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ComprobanteRepository extends JpaRepository<Comprobante, Integer> {
    Optional<Comprobante> findBySaleCode(String saleCode);
    Optional<Comprobante> findByOrderCode(String orderCode);

    /** Mayor correlativo emitido para una serie (0 si aún no hay ninguno). */
    @Query("SELECT COALESCE(MAX(c.correlativo), 0) FROM Comprobante c WHERE c.serie = :serie")
    Integer findMaxCorrelativoBySerie(@Param("serie") String serie);
}
