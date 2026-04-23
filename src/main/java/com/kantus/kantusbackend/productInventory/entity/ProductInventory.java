package com.kantus.kantusbackend.productInventory.entity;

import com.kantus.kantusbackend.categoryInventory.entity.CategoryInventory;
import com.kantus.kantusbackend.security.auditory.entity.Auditable;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "products_inventory")
public class ProductInventory extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = true)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private CategoryInventory categoryInventory;

    @Column(nullable = false)
    private Boolean status;

    @Column(nullable = false)
    private String unitary;
}