package com.kantus.kantusbackend.servicerequest.service;

import com.kantus.kantusbackend.servicerequest.dto.ServiceRequestCreateRequest;
import com.kantus.kantusbackend.servicerequest.dto.ServiceRequestResponse;
import com.kantus.kantusbackend.servicerequest.dto.ServiceRequestReviewRequest;

import java.util.List;

public interface IServiceRequestService {

    /** Cocinero (o cualquier rol) crea una solicitud */
    ServiceRequestResponse create(Long requestedById, ServiceRequestCreateRequest request);

    /** Admin: ver todas las solicitudes (o filtradas por status) */
    List<ServiceRequestResponse> findAll();

    /** Admin: ver solo las pendientes */
    List<ServiceRequestResponse> findPending();

    /** Cook/Empleado: ver sus propias solicitudes */
    List<ServiceRequestResponse> findMine(Long userId);

    /** Admin aprueba y el sistema aplica el cambio */
    ServiceRequestResponse approve(Long adminId, Long requestId, ServiceRequestReviewRequest review);

    /** Admin rechaza */
    ServiceRequestResponse reject(Long adminId, Long requestId, ServiceRequestReviewRequest review);
}
