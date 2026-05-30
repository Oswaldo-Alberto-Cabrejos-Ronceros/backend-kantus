package com.kantus.kantusbackend.productInventory.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductInventoryRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 4, max = 64, message = "El nombre debe tener entre 4 y 64 caracteres")
    private String name;

    @Size(min = 5, max = 256, message = "La descripción debe tener entre 5 y 256 caracteres")
    private String description;

    @NotNull(message = "La categoría es obligatoria")
    private Integer categoryId;

    @NotBlank(message = "La unidad de medida es obligatoria")
    @Size(min = 2, max = 32, message = "La unidad debe tener entre 2 y 32 caracteres")
    private String unitary;

    @NotNull(message = "La cantidad inicial es obligatoria")
    @Min(value = 0, message = "La cantidad no puede ser negativa")
    private Integer cantidad;

    @NotNull(message = "El stock mínimo es obligatorio")
    @Min(value = 0, message = "El stock mínimo no puede ser negativo")
    private Integer stockMinimo;

    private LocalDate fechaVencimiento;

    private Integer supplierId;
}
