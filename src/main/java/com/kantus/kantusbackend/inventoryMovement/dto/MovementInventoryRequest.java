package com.kantus.kantusbackend.inventoryMovement.dto;

import com.kantus.kantusbackend.inventoryMovement.enums.MovementTypeInventory;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MovementInventoryRequest {
    @NotNull
    private Integer productInventoryId;

    @NotNull
    private MovementTypeInventory tipo;

    @NotNull
    @Positive
    private BigDecimal cantidad;

    /** Obligatorio para MERMA y SALIDA manual; opcional para SALIDA_VENTA */
    private String razon;

    /**
     * Solo aplica cuando tipo = ENTRADA.
     * Si se proporciona, actualiza la fechaVencimiento del insumo con la del nuevo lote.
     */
    private LocalDate fechaVencimiento;
}
