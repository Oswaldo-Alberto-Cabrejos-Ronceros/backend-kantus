package com.kantus.kantusbackend.employee.dto;

import com.kantus.kantusbackend.user.dto.UserRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeUserRequest extends EmployeeRequest {
    @Valid
    @NotNull(message = "Los datos del usuario son obligatorios")
    private UserRequest user;
}