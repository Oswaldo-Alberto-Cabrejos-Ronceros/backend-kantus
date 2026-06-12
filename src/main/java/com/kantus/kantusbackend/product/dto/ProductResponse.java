package com.kantus.kantusbackend.product.dto;

import com.kantus.kantusbackend.promotion.dto.PromotionResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class ProductResponse {
    private Integer id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer categoryId;
    private String categoryName;
    private Boolean status;
    private String imageUrl;

    /** Oferta activa del producto. {@code null} si no tiene. Se enriquece en el servicio. */
    private PromotionResponse promotion;

    /**
     * false cuando algún ingrediente de la receta está por debajo de su stock mínimo:
     * la carta (cliente y mozo) oculta el producto. Se enriquece en el servicio;
     * los productos sin receta siempre están disponibles.
     */
    private Boolean available;

    /**
     * Constructor usado por las proyecciones JPQL del repositorio.
     * La promoción no forma parte de la proyección: se asigna luego vía setter.
     */
    public ProductResponse(Integer id, String name, String description, BigDecimal price,
                           Integer categoryId, String categoryName, Boolean status, String imageUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.status = status;
        this.imageUrl = imageUrl;
    }
}
