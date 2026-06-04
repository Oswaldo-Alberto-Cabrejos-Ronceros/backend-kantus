package com.kantus.kantusbackend.servicerequest.controller;

import com.kantus.kantusbackend.security.session.entity.CustomUserDetails;
import com.kantus.kantusbackend.servicerequest.dto.ServiceRequestCreateRequest;
import com.kantus.kantusbackend.servicerequest.dto.ServiceRequestResponse;
import com.kantus.kantusbackend.servicerequest.dto.ServiceRequestReviewRequest;
import com.kantus.kantusbackend.servicerequest.service.IServiceRequestService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/service-requests")
public class ServiceRequestController {

    private final IServiceRequestService serviceRequestService;

    @Autowired
    public ServiceRequestController(IServiceRequestService serviceRequestService) {
        this.serviceRequestService = serviceRequestService;
    }

    /**
     * [COCINERO / cualquier rol autenticado]
     * Registra una nueva solicitud de servicio.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceRequestResponse create(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestBody @Valid ServiceRequestCreateRequest request) {
        return serviceRequestService.create(currentUser.getId(), request);
    }

    /**
     * [ADMIN]
     * Lista todas las solicitudes (todos los estados).
     */
    @GetMapping
    public List<ServiceRequestResponse> findAll() {
        return serviceRequestService.findAll();
    }

    /**
     * [ADMIN]
     * Lista solo las solicitudes pendientes.
     */
    @GetMapping("/pending")
    public List<ServiceRequestResponse> findPending() {
        return serviceRequestService.findPending();
    }

    /**
     * [CUALQUIER ROL AUTENTICADO]
     * Lista las solicitudes propias del usuario autenticado.
     */
    @GetMapping("/my")
    public List<ServiceRequestResponse> findMine(
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        return serviceRequestService.findMine(currentUser.getId());
    }

    /**
     * [ADMIN]
     * Aprueba la solicitud y aplica el cambio automáticamente.
     */
    @PatchMapping("/{id}/approve")
    public ServiceRequestResponse approve(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long id,
            @RequestBody(required = false) ServiceRequestReviewRequest review) {
        if (review == null) review = new ServiceRequestReviewRequest();
        return serviceRequestService.approve(currentUser.getId(), id, review);
    }

    /**
     * [ADMIN]
     * Rechaza la solicitud.
     */
    @PatchMapping("/{id}/reject")
    public ServiceRequestResponse reject(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long id,
            @RequestBody(required = false) ServiceRequestReviewRequest review) {
        if (review == null) review = new ServiceRequestReviewRequest();
        return serviceRequestService.reject(currentUser.getId(), id, review);
    }
}
