package com.kantus.kantusbackend.inventoryMovement.dto;

import com.kantus.kantusbackend.inventoryMovement.enums.MovementTypeInventory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
    private Integer cantidad;

    @NotBlank
    private String razon;
}
