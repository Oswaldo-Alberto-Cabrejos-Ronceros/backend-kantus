package com.kantus.kantusbackend.category.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CategoryRequest {
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 4 ,max = 48, message = "El nombre debe tener entre 4 y 48 caracteres")
    private String name;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(min = 10 ,max = 256, message = "La descripción debe tener entre 10 y 256 caracteres")
    private String description;
}