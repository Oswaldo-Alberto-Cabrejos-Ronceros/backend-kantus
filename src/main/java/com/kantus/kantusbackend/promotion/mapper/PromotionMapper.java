package com.kantus.kantusbackend.promotion.mapper;

import com.kantus.kantusbackend.promotion.dto.PromotionResponse;
import com.kantus.kantusbackend.promotion.entity.Promotion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface PromotionMapper {

    @Mapping(source = "product.id", target = "productId")
    PromotionResponse toResponse(Promotion promotion);
}
