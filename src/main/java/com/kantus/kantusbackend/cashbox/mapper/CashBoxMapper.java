package com.kantus.kantusbackend.cashbox.mapper;

import com.kantus.kantusbackend.cashbox.dto.CashBoxRequest;
import com.kantus.kantusbackend.cashbox.dto.CashBoxResponse;
import com.kantus.kantusbackend.cashbox.dto.MovementCashboxRequest;
import com.kantus.kantusbackend.cashbox.dto.MovementCashboxResponse;
import com.kantus.kantusbackend.cashbox.entity.CashBox;
import com.kantus.kantusbackend.cashbox.entity.MovementCashbox;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface CashBoxMapper {
    @Mapping(target = "employee", ignore = true)
    CashBox toEntity(CashBoxRequest request);

    @Mapping(target = "employeeId", source = "employee.id")
    @Mapping(target = "employeeName", source = "employee.name")
    @Mapping(target = "employeeLastname", source = "employee.lastname")
    CashBoxResponse toResponse(CashBox cashBox);

    @Mapping(target = "cashBoxId", source = "cashBox.id")
    MovementCashboxResponse toResponse(MovementCashbox movement);
    
    MovementCashbox toEntity(MovementCashboxRequest request);
}
