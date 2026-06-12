package com.kantus.kantusbackend.promotion.repository;

import com.kantus.kantusbackend.promotion.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    /** Oferta activa de un producto (a lo sumo una). */
    Optional<Promotion> findByProductIdAndStatusTrue(Integer productId);

    /** Ofertas activas para un conjunto de productos — usado para enriquecer listados sin N+1. */
    List<Promotion> findByProductIdInAndStatusTrue(List<Integer> productIds);
}
