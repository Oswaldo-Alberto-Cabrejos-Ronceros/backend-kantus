package com.kantus.kantusbackend.servicerequest.repository;

import com.kantus.kantusbackend.servicerequest.entity.ServiceRequest;
import com.kantus.kantusbackend.servicerequest.enums.ServiceRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {

    /** Todas las solicitudes con un estado dado, ordenadas de más reciente a más antigua */
    List<ServiceRequest> findByStatusOrderByRequestedAtDesc(ServiceRequestStatus status);

    /** Todas las solicitudes de un usuario en particular */
    @Query("SELECT sr FROM ServiceRequest sr WHERE sr.requestedBy.id = :userId ORDER BY sr.requestedAt DESC")
    List<ServiceRequest> findByRequestedByIdOrderByRequestedAtDesc(@Param("userId") Long userId);

    /** Todas las solicitudes (admin view) */
    List<ServiceRequest> findAllByOrderByRequestedAtDesc();
}
