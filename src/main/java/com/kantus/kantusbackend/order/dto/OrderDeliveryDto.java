package com.kantus.kantusbackend.order.dto;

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
public class OrderDeliveryDto {
    private Integer id;
    private String code;
    private String status;
    private String customerName;
    private String customerPhone;
    private String customerEmail;
    private String customerDni;
    private String address;
    private BigDecimal totalPrice;
    private LocalDateTime time;
    private String paymentMethod;
    private List<OrderDeliveryItemDto> products;
}
