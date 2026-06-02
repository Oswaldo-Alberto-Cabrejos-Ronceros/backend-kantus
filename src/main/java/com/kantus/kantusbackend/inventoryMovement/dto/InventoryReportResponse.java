package com.kantus.kantusbackend.inventoryMovement.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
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
    private BigDecimal cantidadEntradas;
    private BigDecimal cantidadSalidas;
    private Integer lowStockCount;
    private Integer expiringCount;
    private Integer expiredCount;
    private Integer totalMermas;
    private BigDecimal cantidadMermas;
    private List<MovementSummary> topMovements;
    private List<CategorySummary> byCategory;
    private List<SupplierSummary> bySupplier;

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

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CategorySummary {
        private String categoryName;
        private Integer totalEntradas;
        private Integer totalSalidas;
        private Integer totalMermas;
        private BigDecimal cantidadEntradas;
        private BigDecimal cantidadMermas;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SupplierSummary {
        private String supplierName;
        private Integer totalEntradas;
        private BigDecimal cantidadEntradas;
    }
}
