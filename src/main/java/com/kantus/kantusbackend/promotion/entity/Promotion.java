package com.kantus.kantusbackend.promotion.entity;

import com.kantus.kantusbackend.product.entity.Product;
import com.kantus.kantusbackend.promotion.enums.DiscountType;
import com.kantus.kantusbackend.security.auditory.entity.Auditable;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "promotions")
public class Promotion extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DiscountType tipo;

    /** Porcentaje (0-100) cuando tipo = PORCENTAJE, o monto en S/ cuando tipo = PRECIO. */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDateTime fechaInicio;

    /** {@code null} = oferta sin fecha de vencimiento. */
    @Column(name = "fecha_fin")
    private LocalDateTime fechaFin;

    /** {@code true} = oferta activa. Solo puede existir una activa por producto. */
    @Column(nullable = false)
    private Boolean status;
}
