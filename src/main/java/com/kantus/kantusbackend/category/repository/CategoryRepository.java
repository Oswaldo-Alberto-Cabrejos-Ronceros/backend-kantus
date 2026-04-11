package com.kantus.kantusbackend.category.repository;

import com.kantus.kantusbackend.category.dto.CategoryResponse;
import com.kantus.kantusbackend.category.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
    boolean existsByName(String name);
    boolean existsById(Integer id);

    @Query("SELECT new com.peruanojapones.peruanojapones.category.dto.CategoryResponse(c.id, c.name, c.description, c.status) FROM Category c WHERE c.id = :id")
    Optional<CategoryResponse> findCategoryResponseById(@Param("id") Integer id);

    @Query("SELECT new com.peruanojapones.peruanojapones.category.dto.CategoryResponse(c.id, c.name, c.description, c.status) FROM Category c")
    List<CategoryResponse> findAllCategoryResponse();

    @Query("SELECT new com.peruanojapones.peruanojapones.category.dto.CategoryResponse(c.id, c.name, c.description, c.status) " +
            "FROM Category c " +
            "WHERE (:name IS NULL OR LOWER(CAST(c.name AS text)) LIKE LOWER(CONCAT('%', CAST(:name AS text), '%'))) " +
            "AND (:status IS NULL OR c.status = :status)")
    Page<CategoryResponse> findCategoriesWithFilters(
            @Param("name") String name,
            @Param("status") Boolean status,
            Pageable pageable
    );
}