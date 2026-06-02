package com.kantus.kantusbackend.recipe.entity;

import com.kantus.kantusbackend.product.entity.Product;
import com.kantus.kantusbackend.productInventory.entity.ProductInventory;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "recipe_items",
       uniqueConstraints = @UniqueConstraint(columnNames = {"product_id", "ingredient_id"}))
public class RecipeItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** Producto del menú al que pertenece esta receta */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /** Insumo/ingrediente del almacén */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ingredient_id", nullable = false)
    private ProductInventory ingredient;

    /**
     * Cantidad del ingrediente que se consume por cada unidad vendida del producto.
     * Usa la misma unidad de medida que ProductInventory.unitary.
     * Ejemplo: 1.2 (kg), 200 (g), 0.5 (litros)
     */
    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal quantity;
}
