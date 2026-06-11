package com.kantus.kantusbackend.order.service;

import com.kantus.kantusbackend.order.dto.OrderDeliveryDto;
import com.kantus.kantusbackend.order.dto.OrderRequest;
import com.kantus.kantusbackend.order.dto.OrderResponse;
import com.kantus.kantusbackend.order.entity.Order;
import com.kantus.kantusbackend.order.enums.OrderStatus;
import com.kantus.kantusbackend.order.enums.OrderType;
import org.springframework.data.domain.Page;

public interface IOrderService {
    OrderResponse getOrderById(Integer id);
    OrderResponse getOrderByCode(String code);
    java.util.List<OrderResponse> getActiveOrdersByTable(Integer tableId);
    Order getOrderEntityById(Integer id);
    Page<OrderResponse> getOrders(OrderType type, OrderStatus status, int page, int size);
    OrderResponse createOrder(OrderRequest request);
    OrderResponse updateOrderStatus(Integer id, OrderStatus status);
    OrderResponse cancelOrder(Integer id);
    Page<OrderDeliveryDto> getDeliveryOrders(String status, int page, int size);
}
