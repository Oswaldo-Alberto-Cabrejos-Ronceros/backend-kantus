package com.kantus.kantusbackend.cashbox.dto;

import com.kantus.kantusbackend.cashbox.enums.CashBoxStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CashBoxResponse {
    private Integer id;
    private String name;
    private BigDecimal openingAmount;
    private BigDecimal currentBalance;
    private BigDecimal collectedSales;
    private LocalDateTime openingTime;
    private LocalDateTime closingTime;
    private BigDecimal closingAmount;
    /** Acumulado de pagos digitales (Yape, Tarjeta, etc.) — no es efectivo físico */
    private BigDecimal digitalBalance;
    private CashBoxStatus status;
    private Long employeeId;
    private String employeeName;
    private String employeeLastname;
}
