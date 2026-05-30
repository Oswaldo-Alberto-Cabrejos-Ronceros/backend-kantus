package com.kantus.kantusbackend.inventoryMovement.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InventoryReportResponse {
    private LocalDate startDate;
    private LocalDate endDate;
    private String period;
    private Integer totalProducts;
    private Integer totalEntradas;
    private Integer totalSalidas;
    private Integer cantidadEntradas;
    private Integer cantidadSalidas;
    private Integer lowStockCount;
    private Integer expiringCount;
    private Integer expiredCount;
    private List<MovementSummary> topMovements;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MovementSummary {
        private Integer productId;
        private String productName;
        private Integer totalEntradas;
        private Integer totalSalidas;
    }
}
