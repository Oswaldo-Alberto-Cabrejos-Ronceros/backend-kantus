package com.kantus.kantusbackend.employee.service;

import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import com.kantus.kantusbackend.employee.dto.EmployeeRequest;
import com.kantus.kantusbackend.employee.dto.EmployeeResponse;
import com.kantus.kantusbackend.employee.dto.EmployeeUserRequest;
import com.kantus.kantusbackend.employee.entity.Employee;
import com.kantus.kantusbackend.employee.mapper.EmployeeMapper;
import com.kantus.kantusbackend.employee.repository.EmployeeRepository;
import com.kantus.kantusbackend.person.service.IPersonService;
import com.kantus.kantusbackend.user.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeServiceImpl implements IEmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;
    private final IUserService userService;
    private final IPersonService personService;

    @Autowired
    public EmployeeServiceImpl(EmployeeRepository employeeRepository,
                               EmployeeMapper employeeMapper,
                               IUserService userService,
                               IPersonService personService) {
        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
        this.userService = userService;
        this.personService = personService;
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        return employeeRepository.findEmployeeResponseById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getAllEmployees() {
        return employeeRepository.findAllEmployeeResponse();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> searchEmployees(String name, Boolean status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return employeeRepository.findEmployeesWithFilters(name, status, pageable);
    }

    @Override
    @Transactional
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        personService.validateDocument(request.getDocumentNumber());

        Employee employee = employeeMapper.toEntity(request);
        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    public EmployeeResponse createEmployeeWithUser(EmployeeUserRequest request) {
        personService.validateDocument(request.getDocumentNumber());

        Employee employee = employeeMapper.toEntity(request);
        employee = employeeRepository.save(employee);

        userService.createUserForPerson(request.getUser(), employee);

        return employeeMapper.toResponse(employee);
    }

    @Override
    @Transactional
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado"));

        if (!employee.getDocumentNumber().equals(request.getDocumentNumber())) {

            personService.validateDocument(request.getDocumentNumber());
        }


        employee.setName(request.getName());
        employee.setLastname(request.getLastname());
        employee.setDocumentType(request.getDocumentType());
        employee.setDocumentNumber(request.getDocumentNumber());


        employee.setPosition(request.getPosition());
        employee.setContractType(request.getContractType());
        employee.setWeeklyHours(request.getWeeklyHours());
        employee.setHourlyWage(request.getHourlyWage());

        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    public void activateEmployee(Long id) {
        Employee employee = employeeRepository.findById(id).orElseThrow();
        employee.setStatus(true);
        employeeRepository.save(employee);
    }

    @Override
    @Transactional
    public void deactivateEmployee(Long id) {
        Employee employee = employeeRepository.findById(id).orElseThrow();
        employee.setStatus(false);
        employeeRepository.save(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeByUserId(Long userId) {
        return employeeRepository.findEmployeeResponseByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado para el usuario especificado"));
    }
}