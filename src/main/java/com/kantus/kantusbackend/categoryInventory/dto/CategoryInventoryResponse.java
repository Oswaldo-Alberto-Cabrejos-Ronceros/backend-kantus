package com.kantus.kantusbackend.categoryInventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CategoryInventoryResponse {
    @NotNull
    private Integer id;

    @NotBlank
    private String name;

    private String description;

    @NotNull
    private Boolean status;
}