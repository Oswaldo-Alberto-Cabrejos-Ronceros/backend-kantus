package com.kantus.kantusbackend.employee.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeRequest {
    @NotBlank private String name;
    @NotBlank private String lastname;
    @NotBlank private String documentType;
    @NotNull private Integer documentNumber;

    @NotBlank private String position;
    @NotBlank private String contractType;
    @NotNull @Positive private Integer weeklyHours;
    @NotNull @Positive private BigDecimal hourlyWage;
}