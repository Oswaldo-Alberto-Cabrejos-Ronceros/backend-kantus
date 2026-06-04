package com.kantus.kantusbackend.recipe.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RecipeItemResponse {
    private Integer id;
    private Integer ingredientId;
    private String ingredientName;
    private String unitary;
    private BigDecimal quantity;
}
