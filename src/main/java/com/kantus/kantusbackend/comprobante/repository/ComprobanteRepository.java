package com.kantus.kantusbackend.comprobante.repository;

import com.kantus.kantusbackend.comprobante.entity.Comprobante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ComprobanteRepository extends JpaRepository<Comprobante, Integer> {
    Optional<Comprobante> findBySaleCode(String saleCode);
    Optional<Comprobante> findByOrderCode(String orderCode);
}
