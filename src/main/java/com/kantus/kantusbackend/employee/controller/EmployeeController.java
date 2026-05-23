package com.kantus.kantusbackend.employee.controller;

import com.kantus.kantusbackend.employee.dto.EmployeeRequest;
import com.kantus.kantusbackend.employee.dto.EmployeeResponse;
import com.kantus.kantusbackend.employee.dto.EmployeeUserRequest;
import com.kantus.kantusbackend.employee.service.IEmployeeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Future: /api/v1/employees
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final IEmployeeService employeeService;

    public EmployeeController(IEmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public List<EmployeeResponse> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    @GetMapping("/search")
    public Page<EmployeeResponse> searchEmployees(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return employeeService.searchEmployees(name, status, page, size);
    }

    @GetMapping("/{id}")
    public EmployeeResponse getEmployeeById(@PathVariable Long id) {
        return employeeService.getEmployeeById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse createEmployee(@Valid @RequestBody EmployeeRequest request) {
        return employeeService.createEmployee(request);
    }

    @PostMapping("/with-user")
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse createEmployeeWithUser(@Valid @RequestBody EmployeeUserRequest request) {
        return employeeService.createEmployeeWithUser(request);
    }

    @PutMapping("/{id}")
    public EmployeeResponse updateEmployee(@PathVariable Long id, @Valid @RequestBody EmployeeRequest request) {
        return employeeService.updateEmployee(id, request);
    }

    @PatchMapping("/{id}/activate")
    public void activateEmployee(@PathVariable Long id) {
        employeeService.activateEmployee(id);
    }

    @PatchMapping("/{id}/deactivate")
    public void deactivateEmployee(@PathVariable Long id) {
        employeeService.deactivateEmployee(id);
    }

    @GetMapping("/user/{userId}")
    public EmployeeResponse getEmployeeByUserId(@PathVariable Long userId) {
        return employeeService.getEmployeeByUserId(userId);
    }
}