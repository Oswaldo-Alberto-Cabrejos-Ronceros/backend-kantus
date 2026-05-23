package com.kantus.kantusbackend.order.mapper;

import com.kantus.kantusbackend.order.dto.OrderDeliveryDto;
import com.kantus.kantusbackend.order.dto.OrderDeliveryItemDto;
import com.kantus.kantusbackend.order.dto.OrderItemResponse;
import com.kantus.kantusbackend.order.dto.OrderResponse;
import com.kantus.kantusbackend.order.entity.Order;
import com.kantus.kantusbackend.order.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "tableId", source = "table.id")
    @Mapping(target = "tableName", source = "table.name")
    OrderResponse toResponse(Order order);

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "productImageUrl", source = "product.imageUrl")
    @Mapping(target = "subtotal", expression = "java(orderItem.getPriceUnitary().multiply(new java.math.BigDecimal(orderItem.getQuantity())))")
    OrderItemResponse toResponse(OrderItem orderItem);

    @Mapping(target = "status",   expression = "java(order.getStatus().name())")
    @Mapping(target = "address",  source = "location")
    @Mapping(target = "time",     source = "createdAt")
    @Mapping(target = "products", source = "items")
    OrderDeliveryDto toDeliveryDto(Order order);

    @Mapping(target = "id",           source = "product.id")
    @Mapping(target = "name",         source = "product.name")
    @Mapping(target = "priceUnitary", source = "priceUnitary")
    OrderDeliveryItemDto toDeliveryItemDto(OrderItem orderItem);
}
