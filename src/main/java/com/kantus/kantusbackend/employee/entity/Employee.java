package com.kantus.kantusbackend.employee.entity;

import com.kantus.kantusbackend.person.entity.Person;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "employee")
@PrimaryKeyJoinColumn(name = "person_id")
public class Employee extends Person {

    @Column(nullable = false)
    private String position;

    @Column(name = "contract_type", nullable = false)
    private String contractType;

    @Column(name = "weekly_hours", nullable = false)
    private Integer weeklyHours;

    @Column(name = "hourly_wage", nullable = false, precision = 10, scale = 2)
    private BigDecimal hourlyWage;
}