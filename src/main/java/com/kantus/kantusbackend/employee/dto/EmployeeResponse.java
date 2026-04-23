package com.kantus.kantusbackend.employee.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeResponse {
    private Integer id;

    private String name;
    private String lastname;
    private String documentType;
    private Integer documentNumber;
    private Boolean status;

    private String position;
    private String contractType;
    private Integer weeklyHours;
    private BigDecimal hourlyWage;
}