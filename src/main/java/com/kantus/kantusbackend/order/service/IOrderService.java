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
    Order getOrderEntityById(Integer id);
    Page<OrderResponse> getOrders(OrderType type, OrderStatus status, int page, int size);
    OrderResponse createOrder(OrderRequest request);
    OrderResponse updateOrderStatus(Integer id, OrderStatus status);
    Page<OrderDeliveryDto> getDeliveryOrders(String status, int page, int size);
}
