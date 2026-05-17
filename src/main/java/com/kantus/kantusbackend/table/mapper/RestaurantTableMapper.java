package com.kantus.kantusbackend.table.mapper;

import com.kantus.kantusbackend.table.dto.RestaurantTableRequest;
import com.kantus.kantusbackend.table.dto.RestaurantTableResponse;
import com.kantus.kantusbackend.table.entity.RestaurantTable;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface RestaurantTableMapper {
    RestaurantTable toEntity(RestaurantTableRequest request);
    RestaurantTableResponse toResponse(RestaurantTable restaurantTable);
}
