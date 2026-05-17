package com.kantus.kantusbackend.order.dto;

import com.kantus.kantusbackend.order.enums.OrderStatus;
import com.kantus.kantusbackend.order.enums.OrderType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponse {
    private Integer id;
    private String code;
    private OrderStatus status;
    private OrderType type;
    
    // Salon fields
    private Integer tableId;
    private String tableName;

    private BigDecimal totalPrice;
    
    // Delivery fields
    private String customerName;
    private String customerPhone;
    private String customerEmail;
    private String customerDni;
    private String location;
    private String paymentMethod;
    
    private LocalDateTime createdAt;
    
    private List<OrderItemResponse> items;
}
