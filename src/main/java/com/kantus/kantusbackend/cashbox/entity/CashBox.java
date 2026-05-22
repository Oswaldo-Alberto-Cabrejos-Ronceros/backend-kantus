package com.kantus.kantusbackend.cashbox.entity;

import com.kantus.kantusbackend.cashbox.enums.CashBoxStatus;
import com.kantus.kantusbackend.employee.entity.Employee;
import com.kantus.kantusbackend.security.auditory.entity.Auditable;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "cash_boxes")
public class CashBox extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(name = "opening_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal openingAmount;

    @Column(name = "current_balance", nullable = false, precision = 10, scale = 2)
    private BigDecimal currentBalance;

    @Column(name = "collected_sales", nullable = false, precision = 10, scale = 2)
    private BigDecimal collectedSales;

    @Column(name = "opening_time", nullable = false)
    private LocalDateTime openingTime;

    @Column(name = "closing_time")
    private LocalDateTime closingTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CashBoxStatus status;

    @OneToMany(mappedBy = "cashBox", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MovementCashbox> movements = new ArrayList<>();
}
