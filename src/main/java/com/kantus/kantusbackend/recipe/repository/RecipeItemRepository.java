package com.kantus.kantusbackend.recipe.repository;

import com.kantus.kantusbackend.recipe.entity.RecipeItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecipeItemRepository extends JpaRepository<RecipeItem, Integer> {

    @Query("SELECT r FROM RecipeItem r JOIN FETCH r.ingredient WHERE r.product.id = :productId")
    List<RecipeItem> findByProductId(@Param("productId") Integer productId);

    /**
     * IDs de productos del menú con al menos un ingrediente por debajo de su stock
     * mínimo. Esos productos se marcan como no disponibles y la carta los oculta.
     */
    @Query("SELECT DISTINCT r.product.id FROM RecipeItem r WHERE r.ingredient.cantidad < r.ingredient.stockMinimo")
    List<Integer> findProductIdsWithIngredientBelowMinStock();

    void deleteByProductId(Integer productId);
}
