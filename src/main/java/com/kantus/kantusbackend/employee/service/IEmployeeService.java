package com.kantus.kantusbackend.employee.service;

import com.kantus.kantusbackend.employee.dto.EmployeeRequest;
import com.kantus.kantusbackend.employee.dto.EmployeeResponse;
import com.kantus.kantusbackend.employee.dto.EmployeeUserRequest;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IEmployeeService {
    EmployeeResponse getEmployeeById(Integer id);
    List<EmployeeResponse> getAllEmployees();
    Page<EmployeeResponse> searchEmployees(String name, Boolean status, int page, int size);
    EmployeeResponse createEmployee(EmployeeRequest request);
    EmployeeResponse createEmployeeWithUser(EmployeeUserRequest request);
    EmployeeResponse updateEmployee(Integer id, EmployeeRequest request);
    void activateEmployee(Integer id);
    void deactivateEmployee(Integer id);
}