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

    // Búsqueda pública por código (ORD-XXXX) para el seguimiento del cliente sin login.
    @EntityGraph(attributePaths = {"table", "items", "items.product"})
    Optional<Order> findByCode(String code);

    // Pedidos abiertos de una mesa (no entregados/cancelados) — para la cuenta de mesa.
    @EntityGraph(attributePaths = {"table", "items", "items.product"})
    java.util.List<Order> findByTable_IdAndStatusNotInOrderByCreatedAtAsc(Integer tableId, java.util.Collection<OrderStatus> statuses);

    // Sin items en el EntityGraph: evita el warning firstResult/maxResults+collection fetch.
    // Los items se cargan en lote (BatchSize=30) automáticamente al accederlos.
    @EntityGraph(attributePaths = {"table"})
    Page<Order> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"table"})
    Page<Order> findByTypeAndStatus(OrderType type, OrderStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"table"})
    Page<Order> findByType(OrderType type, Pageable pageable);

    @org.springframework.data.jpa.repository.Query("SELECT new com.kantus.kantusbackend.product.dto.ProductTopDto(p.id, p.name, SUM(oi.quantity), SUM(oi.quantity * oi.priceUnitary)) " +
            "FROM Order o JOIN o.items oi JOIN oi.product p " +
            "WHERE o.status = :status " +
            "GROUP BY p.id, p.name " +
            "ORDER BY SUM(oi.quantity) DESC")
    java.util.List<com.kantus.kantusbackend.product.dto.ProductTopDto> findTopProducts(@org.springframework.data.repository.query.Param("status") OrderStatus status, Pageable pageable);
}
