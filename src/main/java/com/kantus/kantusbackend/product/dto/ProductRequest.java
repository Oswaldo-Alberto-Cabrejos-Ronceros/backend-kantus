package com.kantus.kantusbackend.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductRequest {
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 4 ,max = 64, message = "El nombre debe tener entre 4 y 64 caracteres")
    private String name;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(min = 10 ,max = 256, message = "La descripción debe tener entre 10 y 256 caracteres")
    private String description;

    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor a cero")
    private BigDecimal price;

    @NotNull(message = "La categoría es obligatoria")
    private Integer categoryId;

    /** URL de imagen en Cloudinary (opcional). El frontend sube directo a Cloudinary
     *  y solo envía la URL resultante — el backend no toca el archivo. */
    private String imageUrl;
}