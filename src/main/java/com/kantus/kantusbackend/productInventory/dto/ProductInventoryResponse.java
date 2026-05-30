package com.kantus.kantusbackend.productInventory.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductInventoryResponse {
    private Integer id;
    private String name;
    private String description;
    private Integer categoryId;
    private String categoryName;
    private Boolean status;
    private String unitary;
    private Integer cantidad;
    private Integer stockMinimo;
    private LocalDate fechaVencimiento;
    private Integer supplierId;
    private String supplierName;
}
