package com.kantus.kantusbackend.promotion.service;

import com.kantus.kantusbackend.config.exception.BusinessLogicException;
import com.kantus.kantusbackend.product.entity.Product;
import com.kantus.kantusbackend.product.service.IProductService;
import com.kantus.kantusbackend.promotion.dto.PromotionRequest;
import com.kantus.kantusbackend.promotion.dto.PromotionResponse;
import com.kantus.kantusbackend.promotion.entity.Promotion;
import com.kantus.kantusbackend.promotion.enums.DiscountType;
import com.kantus.kantusbackend.promotion.mapper.PromotionMapper;
import com.kantus.kantusbackend.promotion.repository.PromotionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
public class PromotionServiceImpl implements IPromotionService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final PromotionRepository promotionRepository;
    private final PromotionMapper promotionMapper;
    private final IProductService productService;

    @Autowired
    public PromotionServiceImpl(PromotionRepository promotionRepository,
                                PromotionMapper promotionMapper,
                                IProductService productService) {
        this.promotionRepository = promotionRepository;
        this.promotionMapper = promotionMapper;
        this.productService = productService;
    }

    @Override
    @Transactional
    public PromotionResponse createPromotion(PromotionRequest request) {
        Product product = productService.getProductEntityById(request.getProductId());

        validateValor(request.getTipo(), request.getValor(), product.getPrice());

        // Solo una oferta activa por producto: desactivar la anterior si existe.
        promotionRepository.findByProductIdAndStatusTrue(product.getId())
                .ifPresent(previous -> {
                    previous.setStatus(false);
                    previous.setFechaFin(LocalDateTime.now());
                    promotionRepository.save(previous);
                });

        Promotion promotion = new Promotion();
        promotion.setProduct(product);
        promotion.setTipo(request.getTipo());
        promotion.setValor(request.getValor());
        promotion.setFechaInicio(LocalDateTime.now());
        promotion.setFechaFin(null);
        promotion.setStatus(true);

        return promotionMapper.toResponse(promotionRepository.save(promotion));
    }

    @Override
    @Transactional
    public void removePromotionByProductId(Integer productId) {
        // Valida que el producto exista (lanza ResourceNotFoundException si no).
        productService.getProductEntityById(productId);

        promotionRepository.findByProductIdAndStatusTrue(productId)
                .ifPresent(promotion -> {
                    promotion.setStatus(false);
                    promotion.setFechaFin(LocalDateTime.now());
                    promotionRepository.save(promotion);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal resolveUnitPrice(Integer productId, BigDecimal basePrice) {
        return promotionRepository.findByProductIdAndStatusTrue(productId)
                .map(promotion -> calculateDiscountedPrice(basePrice, promotion))
                .orElse(basePrice);
    }

    /**
     * Calcula el precio con descuento. Nunca devuelve un valor negativo y
     * redondea a 2 decimales (HALF_UP) para alinear con la escala monetaria.
     */
    private BigDecimal calculateDiscountedPrice(BigDecimal basePrice, Promotion promotion) {
        BigDecimal result;
        if (promotion.getTipo() == DiscountType.PORCENTAJE) {
            BigDecimal factor = BigDecimal.ONE.subtract(promotion.getValor().divide(HUNDRED, 4, RoundingMode.HALF_UP));
            result = basePrice.multiply(factor);
        } else {
            result = basePrice.subtract(promotion.getValor());
        }
        if (result.compareTo(BigDecimal.ZERO) < 0) {
            result = BigDecimal.ZERO;
        }
        return result.setScale(2, RoundingMode.HALF_UP);
    }

    private void validateValor(DiscountType tipo, BigDecimal valor, BigDecimal productPrice) {
        if (tipo == DiscountType.PORCENTAJE) {
            if (valor.compareTo(BigDecimal.ZERO) <= 0 || valor.compareTo(HUNDRED) > 0) {
                throw new BusinessLogicException("El porcentaje debe estar entre 0 y 100");
            }
        } else { // PRECIO
            if (valor.compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessLogicException("El monto de descuento debe ser mayor a cero");
            }
            if (valor.compareTo(productPrice) >= 0) {
                throw new BusinessLogicException("El monto de descuento debe ser menor al precio del producto (S/ " + productPrice + ")");
            }
        }
    }
}
