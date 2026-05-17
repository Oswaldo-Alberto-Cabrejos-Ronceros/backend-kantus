package com.kantus.kantusbackend.table.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RestaurantTableRequest {
    @NotBlank
    private String name;

    @jakarta.validation.constraints.NotNull
    @jakarta.validation.constraints.Positive
    private Integer capacity;
}
