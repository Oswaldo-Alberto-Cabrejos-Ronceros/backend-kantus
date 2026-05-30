package com.kantus.kantusbackend.productInventory.mapper;

import com.kantus.kantusbackend.productInventory.dto.ProductInventoryRequest;
import com.kantus.kantusbackend.productInventory.dto.ProductInventoryResponse;
import com.kantus.kantusbackend.productInventory.entity.ProductInventory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface ProductInventoryMapper {

    @Mapping(target = "categoryInventory", ignore = true)
    @Mapping(target = "supplier", ignore = true)
    ProductInventory toEntity(ProductInventoryRequest request);

    @Mapping(source = "categoryInventory.id", target = "categoryId")
    @Mapping(source = "categoryInventory.name", target = "categoryName")
    @Mapping(source = "supplier.id", target = "supplierId")
    @Mapping(source = "supplier.name", target = "supplierName")
    ProductInventoryResponse toResponse(ProductInventory productInventory);
}
