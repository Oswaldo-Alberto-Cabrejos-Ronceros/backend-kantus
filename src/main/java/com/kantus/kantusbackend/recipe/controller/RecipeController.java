package com.kantus.kantusbackend.recipe.controller;

import com.kantus.kantusbackend.recipe.dto.RecipeItemRequest;
import com.kantus.kantusbackend.recipe.dto.RecipeItemResponse;
import com.kantus.kantusbackend.recipe.service.IRecipeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class RecipeController {

    private final IRecipeService recipeService;

    @Autowired
    public RecipeController(IRecipeService recipeService) {
        this.recipeService = recipeService;
    }

    /** IDs de todos los productos que tienen al menos un ítem de receta */
    @GetMapping("/api/recipes/products-with-recipe")
    public List<Integer> getProductsWithRecipe() {
        return recipeService.getProductIdsWithRecipe();
    }

    /** Devuelve la receta actual del producto */
    @GetMapping("/api/products/{productId}/recipe")
    public List<RecipeItemResponse> getRecipe(@PathVariable Integer productId) {
        return recipeService.getRecipeByProductId(productId);
    }

    /** Reemplaza la receta completa del producto */
    @PutMapping("/api/products/{productId}/recipe")
    public List<RecipeItemResponse> saveRecipe(
            @PathVariable Integer productId,
            @RequestBody @Valid List<RecipeItemRequest> items) {
        return recipeService.saveRecipe(productId, items);
    }

    /** Elimina la receta completa del producto */
    @DeleteMapping("/api/products/{productId}/recipe")
    public void deleteRecipe(@PathVariable Integer productId) {
        recipeService.deleteRecipe(productId);
    }
}
