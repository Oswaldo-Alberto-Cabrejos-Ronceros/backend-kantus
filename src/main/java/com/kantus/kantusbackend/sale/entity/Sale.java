package com.kantus.kantusbackend.sale.entity;

import com.kantus.kantusbackend.order.entity.Order;
import com.kantus.kantusbackend.sale.enums.PaymentMethod;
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
@Table(name = "sales")
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, name = "codigo")
    private String code;

    @Column(nullable = false, name = "fecha")
    private LocalDateTime date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "metodo")
    private PaymentMethod paymentMethod;

    @Column(nullable = false, precision = 10, scale = 2, name = "monto")
    private BigDecimal amount;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
}
