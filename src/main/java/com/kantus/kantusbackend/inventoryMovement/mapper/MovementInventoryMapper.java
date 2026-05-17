package com.kantus.kantusbackend.inventoryMovement.mapper;

import com.kantus.kantusbackend.inventoryMovement.dto.MovementInventoryRequest;
import com.kantus.kantusbackend.inventoryMovement.dto.MovementInventoryResponse;
import com.kantus.kantusbackend.inventoryMovement.entity.MovementInventory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface MovementInventoryMapper {
    MovementInventory toEntity(MovementInventoryRequest request);

    @Mapping(target = "productInventoryId", source = "productInventory.id")
    @Mapping(target = "productInventoryName", source = "productInventory.name")
    MovementInventoryResponse toResponse(MovementInventory movement);
}
