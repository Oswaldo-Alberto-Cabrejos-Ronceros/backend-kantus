package com.kantus.kantusbackend.table.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RestaurantTableResponse {
    private Integer id;
    private String name;
    private Boolean occupied;
    private String qrUrl;
    private Integer capacity;
    private Boolean status;
}
