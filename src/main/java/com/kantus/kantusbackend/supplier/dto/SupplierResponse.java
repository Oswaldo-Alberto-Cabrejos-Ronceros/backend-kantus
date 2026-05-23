package com.kantus.kantusbackend.supplier.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SupplierResponse {
    private Integer id;

    @JsonProperty("nombre")
    private String name;

    private String ruc;

    @JsonProperty("contacto")
    private String contact;

    private String email;

    @JsonProperty("telefono")
    private String phone;

    @JsonProperty("estado")
    private Boolean status;
}
