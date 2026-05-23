package com.kantus.kantusbackend.table.repository;

import com.kantus.kantusbackend.table.dto.RestaurantTableResponse;
import com.kantus.kantusbackend.table.entity.RestaurantTable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Integer> {
    boolean existsByName(String name);

    @Query("SELECT new com.kantus.kantusbackend.table.dto.RestaurantTableResponse(t.id, t.name, t.occupied, t.qrUrl, t.capacity, t.status) FROM RestaurantTable t WHERE t.id = :id")
    Optional<RestaurantTableResponse> findRestaurantTableResponseById(@Param("id") Integer id);

    @Query("SELECT new com.kantus.kantusbackend.table.dto.RestaurantTableResponse(t.id, t.name, t.occupied, t.qrUrl, t.capacity, t.status) FROM RestaurantTable t ORDER BY t.id ASC")
    List<RestaurantTableResponse> findAllRestaurantTableResponse();

    @Query("SELECT new com.kantus.kantusbackend.table.dto.RestaurantTableResponse(t.id, t.name, t.occupied, t.qrUrl, t.capacity, t.status) " +
            "FROM RestaurantTable t " +
            "WHERE (:name IS NULL OR LOWER(CAST(t.name AS text)) LIKE LOWER(CONCAT('%', CAST(:name AS text), '%'))) " +
            "AND (:status IS NULL OR t.status = :status)")
    Page<RestaurantTableResponse> findRestaurantTablesWithFilters(
            @Param("name") String name,
            @Param("status") Boolean status,
            Pageable pageable
    );
}
