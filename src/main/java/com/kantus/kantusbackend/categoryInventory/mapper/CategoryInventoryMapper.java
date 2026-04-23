package com.kantus.kantusbackend.categoryInventory.mapper;

import com.kantus.kantusbackend.categoryInventory.dto.CategoryInventoryRequest;
import com.kantus.kantusbackend.categoryInventory.dto.CategoryInventoryResponse;
import com.kantus.kantusbackend.categoryInventory.entity.CategoryInventory;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface CategoryInventoryMapper {
    CategoryInventory toEntity(CategoryInventoryRequest request);

    CategoryInventoryResponse toResponse(CategoryInventory categoryInventory);
}
