package com.kantus.kantusbackend.employee.mapper;

import com.kantus.kantusbackend.employee.dto.EmployeeRequest;
import com.kantus.kantusbackend.employee.dto.EmployeeResponse;
import com.kantus.kantusbackend.employee.dto.EmployeeUserRequest;
import com.kantus.kantusbackend.employee.entity.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface EmployeeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", constant = "true")
    Employee toEntity(EmployeeRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", constant = "true")
    Employee toEntity(EmployeeUserRequest request);

    EmployeeResponse toResponse(Employee employee);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    void updateEntityFromRequest(EmployeeRequest request, @MappingTarget Employee employee);
}
