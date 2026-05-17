package com.kantus.kantusbackend.supplier.dto;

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
    private String nombre;
    private String ruc;
    private String contacto;
    private String email;
    private String telefono;
    private Boolean estado;
}
