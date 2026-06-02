package com.kantus.kantusbackend.recipe.service;

import com.kantus.kantusbackend.recipe.dto.RecipeItemRequest;
import com.kantus.kantusbackend.recipe.dto.RecipeItemResponse;
import com.kantus.kantusbackend.recipe.entity.RecipeItem;

import java.util.List;

public interface IRecipeService {

    /** Devuelve todos los ítems de la receta de un producto */
    List<RecipeItemResponse> getRecipeByProductId(Integer productId);

    /**
     * Reemplaza toda la receta del producto con los nuevos ítems.
     * Si la lista está vacía, elimina la receta.
     */
    List<RecipeItemResponse> saveRecipe(Integer productId, List<RecipeItemRequest> items);

    /** Elimina la receta completa de un producto */
    void deleteRecipe(Integer productId);

    /** Devuelve las entidades RecipeItem (para uso interno en SaleServiceImpl) */
    List<RecipeItem> getRecipeEntitiesByProductId(Integer productId);

    /** Devuelve los IDs de productos que tienen al menos un ítem de receta configurado */
    List<Integer> getProductIdsWithRecipe();
}
