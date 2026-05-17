package com.kantus.kantusbackend.supplier.mapper;

import com.kantus.kantusbackend.supplier.dto.SupplierRequest;
import com.kantus.kantusbackend.supplier.dto.SupplierResponse;
import com.kantus.kantusbackend.supplier.entity.Supplier;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface SupplierMapper {
    Supplier toEntity(SupplierRequest request);
    SupplierResponse toResponse(Supplier supplier);
}
