package com.kantus.kantusbackend.order.repository;

import com.kantus.kantusbackend.order.entity.Order;
import com.kantus.kantusbackend.order.enums.OrderStatus;
import com.kantus.kantusbackend.order.enums.OrderType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Integer> {
    
    @EntityGraph(attributePaths = {"table", "items", "items.product"})
    Optional<Order> findById(Integer id);

    @EntityGraph(attributePaths = {"table", "items", "items.product"})
    Page<Order> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"table", "items", "items.product"})
    Page<Order> findByTypeAndStatus(OrderType type, OrderStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"table", "items", "items.product"})
    Page<Order> findByType(OrderType type, Pageable pageable);
}
