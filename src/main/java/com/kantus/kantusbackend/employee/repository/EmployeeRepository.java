package com.kantus.kantusbackend.employee.repository;

import com.kantus.kantusbackend.employee.dto.EmployeeResponse;
import com.kantus.kantusbackend.employee.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    @Query("SELECT new com.kantus.kantusbackend.employee.dto.EmployeeResponse(" +
            "e.id, e.name, e.lastname, e.documentType, e.documentNumber, e.status, " +
            "e.position, e.contractType, e.weeklyHours, e.hourlyWage) FROM Employee e WHERE e.id = :id")
    Optional<EmployeeResponse> findEmployeeResponseById(@Param("id") Long id);

    @Query("SELECT new com.kantus.kantusbackend.employee.dto.EmployeeResponse(" +
            "e.id, e.name, e.lastname, e.documentType, e.documentNumber, e.status, " +
            "e.position, e.contractType, e.weeklyHours, e.hourlyWage) FROM Employee e")
    List<EmployeeResponse> findAllEmployeeResponse();

    @Query("SELECT new com.kantus.kantusbackend.employee.dto.EmployeeResponse(" +
            "e.id, e.name, e.lastname, e.documentType, e.documentNumber, e.status, " +
            "e.position, e.contractType, e.weeklyHours, e.hourlyWage) " +
            "FROM Employee e " +
            "WHERE (:name IS NULL OR LOWER(CAST(e.name AS text)) LIKE LOWER(CONCAT('%', CAST(:name AS text), '%'))) " +
            "AND (:status IS NULL OR e.status = :status)")
    Page<EmployeeResponse> findEmployeesWithFilters(
            @Param("name") String name,
            @Param("status") Boolean status,
            Pageable pageable
    );

    @Query("SELECT new com.kantus.kantusbackend.employee.dto.EmployeeResponse(" +
            "e.id, e.name, e.lastname, e.documentType, e.documentNumber, e.status, " +
            "e.position, e.contractType, e.weeklyHours, e.hourlyWage) " +
            "FROM Employee e " +
            "WHERE e.id = (SELECT u.person.id FROM User u WHERE u.id = :userId)")
    Optional<EmployeeResponse> findEmployeeResponseByUserId(@Param("userId") Long userId);
}