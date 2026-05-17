package com.kantus.kantusbackend.supplier.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SupplierRequest {
    @NotBlank
    private String nombre;

    @NotBlank
    private String ruc;

    @NotBlank
    private String contacto;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String telefono;
}
