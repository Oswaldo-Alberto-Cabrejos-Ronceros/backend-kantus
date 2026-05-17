package com.kantus.kantusbackend.sale.mapper;

import com.kantus.kantusbackend.sale.dto.SaleRequest;
import com.kantus.kantusbackend.sale.dto.SaleResponse;
import com.kantus.kantusbackend.sale.entity.Sale;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface SaleMapper {
    Sale toEntity(SaleRequest request);

    @Mapping(target = "orderId", source = "order.id")
    @Mapping(target = "orderCode", source = "order.code")
    SaleResponse toResponse(Sale sale);
}
