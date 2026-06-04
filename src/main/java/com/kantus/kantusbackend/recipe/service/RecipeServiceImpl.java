package com.kantus.kantusbackend.recipe.service;

import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import com.kantus.kantusbackend.product.entity.Product;
import com.kantus.kantusbackend.product.repository.ProductRepository;
import com.kantus.kantusbackend.productInventory.entity.ProductInventory;
import com.kantus.kantusbackend.productInventory.repository.ProductInventoryRepository;
import com.kantus.kantusbackend.recipe.dto.RecipeItemRequest;
import com.kantus.kantusbackend.recipe.dto.RecipeItemResponse;
import com.kantus.kantusbackend.recipe.entity.RecipeItem;
import com.kantus.kantusbackend.recipe.repository.RecipeItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecipeServiceImpl implements IRecipeService {

    private final RecipeItemRepository recipeItemRepository;
    private final ProductRepository productRepository;
    private final ProductInventoryRepository productInventoryRepository;

    @Autowired
    public RecipeServiceImpl(RecipeItemRepository recipeItemRepository,
                              ProductRepository productRepository,
                              ProductInventoryRepository productInventoryRepository) {
        this.recipeItemRepository = recipeItemRepository;
        this.productRepository = productRepository;
        this.productInventoryRepository = productInventoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecipeItemResponse> getRecipeByProductId(Integer productId) {
        return recipeItemRepository.findByProductId(productId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public List<RecipeItemResponse> saveRecipe(Integer productId, List<RecipeItemRequest> items) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + productId));

        // Eliminar receta anterior completa
        recipeItemRepository.deleteByProductId(productId);
        recipeItemRepository.flush();

        if (items == null || items.isEmpty()) {
            return List.of();
        }

        List<RecipeItem> newItems = items.stream().map(req -> {
            ProductInventory ingredient = productInventoryRepository.findById(req.getIngredientId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Ingrediente no encontrado con id: " + req.getIngredientId()));

            RecipeItem item = new RecipeItem();
            item.setProduct(product);
            item.setIngredient(ingredient);
            item.setQuantity(req.getQuantity());
            return item;
        }).collect(Collectors.toList());

        return recipeItemRepository.saveAll(newItems).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteRecipe(Integer productId) {
        recipeItemRepository.deleteByProductId(productId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecipeItem> getRecipeEntitiesByProductId(Integer productId) {
        return recipeItemRepository.findByProductId(productId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Integer> getProductIdsWithRecipe() {
        return recipeItemRepository.findAll().stream()
                .map(r -> r.getProduct().getId())
                .distinct()
                .collect(java.util.stream.Collectors.toList());
    }

    private RecipeItemResponse toResponse(RecipeItem item) {
        RecipeItemResponse res = new RecipeItemResponse();
        res.setId(item.getId());
        res.setIngredientId(item.getIngredient().getId());
        res.setIngredientName(item.getIngredient().getName());
        res.setUnitary(item.getIngredient().getUnitary());
        res.setQuantity(item.getQuantity());
        return res;
    }
}
