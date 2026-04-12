package com.kantus.kantusbackend.categoryInventory.repository;

import com.kantus.kantusbackend.categoryInventory.dto.CategoryInventoryResponse;
import com.kantus.kantusbackend.categoryInventory.entity.CategoryInventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoryInventoryRepository extends JpaRepository<CategoryInventory, Integer> {
    boolean existsByName(String name);
    boolean existsById(Integer id);

    @Query("SELECT new com.peruanojapones.peruanojapones.categoryinventory.dto.CategoryInventoryResponse(c.id, c.name, c.description, c.status) FROM CategoryInventory c WHERE c.id = :id")
    Optional<CategoryInventoryResponse> findCategoryInventoryResponseById(@Param("id") Integer id);

    @Query("SELECT new com.peruanojapones.peruanojapones.categoryinventory.dto.CategoryInventoryResponse(c.id, c.name, c.description, c.status) FROM CategoryInventory c")
    List<CategoryInventoryResponse> findAllCategoryInventoryResponse();

    @Query("SELECT new com.peruanojapones.peruanojapones.categoryinventory.dto.CategoryInventoryResponse(c.id, c.name, c.description, c.status) " +
            "FROM CategoryInventory c " +
            "WHERE (:name IS NULL OR LOWER(CAST(c.name AS text)) LIKE LOWER(CONCAT('%', CAST(:name AS text), '%'))) " +
            "AND (:status IS NULL OR c.status = :status)")
    Page<CategoryInventoryResponse> findCategoriesInventoryWithFilters(
            @Param("name") String name,
            @Param("status") Boolean status,
            Pageable pageable
    );
}
