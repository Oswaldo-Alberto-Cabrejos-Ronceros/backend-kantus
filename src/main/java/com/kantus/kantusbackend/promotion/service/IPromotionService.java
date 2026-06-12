package com.kantus.kantusbackend.promotion.service;

import com.kantus.kantusbackend.promotion.dto.PromotionRequest;
import com.kantus.kantusbackend.promotion.dto.PromotionResponse;

import java.math.BigDecimal;

public interface IPromotionService {

    /**
     * Crea una oferta para un producto. Si el producto ya tenía una oferta activa,
     * esa se desactiva (solo una activa por producto).
     */
    PromotionResponse createPromotion(PromotionRequest request);

    /**
     * Desactiva la oferta activa de un producto. Idempotente: si el producto
     * no tiene oferta activa no hace nada (pero valida que el producto exista).
     */
    void removePromotionByProductId(Integer productId);

    /**
     * Devuelve el precio unitario a cobrar por un producto aplicando su oferta
     * activa (si la tiene). Si no hay oferta, devuelve {@code basePrice} sin cambios.
     * Punto único de la lógica de cálculo de descuento, reutilizado al crear pedidos.
     */
    BigDecimal resolveUnitPrice(Integer productId, BigDecimal basePrice);
}
