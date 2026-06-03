package com.kantus.kantusbackend.inventoryMovement.dto;

import com.kantus.kantusbackend.inventoryMovement.enums.MovementTypeInventory;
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
public class MovementInventoryResponse {
    private Integer id;
    private Integer productInventoryId;
    private String productInventoryName;
    private LocalDateTime fecha;
    private MovementTypeInventory tipo;
    private BigDecimal cantidad;
    private String razon;
    private Integer saleId;
}
