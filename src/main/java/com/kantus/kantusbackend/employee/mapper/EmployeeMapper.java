package com.kantus.kantusbackend.employee.mapper;

import com.kantus.kantusbackend.employee.dto.EmployeeRequest;
import com.kantus.kantusbackend.employee.dto.EmployeeResponse;
import com.kantus.kantusbackend.employee.entity.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface EmployeeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", constant = "true")
    Employee toEntity(EmployeeRequest request);

    EmployeeResponse toResponse(Employee employee);
}