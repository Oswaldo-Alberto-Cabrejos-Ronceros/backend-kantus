package com.kantus.kantusbackend.supplier.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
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
    @JsonProperty("nombre")
    private String name;

    @NotBlank
    private String ruc;

    @NotBlank
    @JsonProperty("contacto")
    private String contact;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @JsonProperty("telefono")
    private String phone;
}
