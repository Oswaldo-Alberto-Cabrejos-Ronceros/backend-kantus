package com.kantus.kantusbackend.servicerequest.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kantus.kantusbackend.config.exception.BadRequestException;
import com.kantus.kantusbackend.config.exception.ResourceNotFoundException;
import com.kantus.kantusbackend.product.repository.ProductRepository;
import com.kantus.kantusbackend.recipe.dto.RecipeItemRequest;
import com.kantus.kantusbackend.recipe.service.IRecipeService;
import com.kantus.kantusbackend.servicerequest.dto.ServiceRequestCreateRequest;
import com.kantus.kantusbackend.servicerequest.dto.ServiceRequestResponse;
import com.kantus.kantusbackend.servicerequest.dto.ServiceRequestReviewRequest;
import com.kantus.kantusbackend.servicerequest.entity.ServiceRequest;
import com.kantus.kantusbackend.servicerequest.enums.ServiceRequestStatus;
import com.kantus.kantusbackend.servicerequest.enums.ServiceRequestType;
import com.kantus.kantusbackend.servicerequest.repository.ServiceRequestRepository;
import com.kantus.kantusbackend.user.entity.User;
import com.kantus.kantusbackend.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ServiceRequestServiceImpl implements IServiceRequestService {

    private final ServiceRequestRepository serviceRequestRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final IRecipeService recipeService;
    private final ObjectMapper objectMapper;

    @Autowired
    public ServiceRequestServiceImpl(
            ServiceRequestRepository serviceRequestRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            IRecipeService recipeService,
            ObjectMapper objectMapper) {
        this.serviceRequestRepository = serviceRequestRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.recipeService = recipeService;
        this.objectMapper = objectMapper;
    }

    // ── Registro ─────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public ServiceRequestResponse create(Long requestedById, ServiceRequestCreateRequest request) {
        User requester = userRepository.findById(requestedById)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + requestedById));

        ServiceRequest sr = new ServiceRequest();
        sr.setType(request.getType());
        sr.setStatus(ServiceRequestStatus.PENDING);
        sr.setRequestedBy(requester);
        sr.setEntityId(request.getEntityId());
        sr.setPayload(request.getPayload());
        sr.setJustification(request.getJustification());
        sr.setRequestedAt(LocalDateTime.now());

        return toResponse(serviceRequestRepository.save(sr));
    }

    // ── Consultas ─────────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<ServiceRequestResponse> findAll() {
        return serviceRequestRepository.findAllByOrderByRequestedAtDesc()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceRequestResponse> findPending() {
        return serviceRequestRepository
                .findByStatusOrderByRequestedAtDesc(ServiceRequestStatus.PENDING)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceRequestResponse> findMine(Long userId) {
        return serviceRequestRepository.findByRequestedByIdOrderByRequestedAtDesc(userId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // ── Revisión ─────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public ServiceRequestResponse approve(Long adminId, Long requestId, ServiceRequestReviewRequest review) {
        ServiceRequest sr = findAndValidatePending(requestId);
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin no encontrado: " + adminId));

        // Aplicar el cambio según el tipo
        applyChange(sr);

        // Marcar como aprobado
        sr.setStatus(ServiceRequestStatus.APPROVED);
        sr.setAdminComment(review.getAdminComment());
        sr.setReviewedAt(LocalDateTime.now());
        sr.setReviewedBy(admin);

        return toResponse(serviceRequestRepository.save(sr));
    }

    @Override
    @Transactional
    public ServiceRequestResponse reject(Long adminId, Long requestId, ServiceRequestReviewRequest review) {
        ServiceRequest sr = findAndValidatePending(requestId);
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin no encontrado: " + adminId));

        sr.setStatus(ServiceRequestStatus.REJECTED);
        sr.setAdminComment(review.getAdminComment());
        sr.setReviewedAt(LocalDateTime.now());
        sr.setReviewedBy(admin);

        return toResponse(serviceRequestRepository.save(sr));
    }

    // ── Lógica de aplicación de cambios ──────────────────────────────────────────

    /**
     * Aplica el cambio propuesto en la solicitud.
     * Extender este método para nuevos tipos de solicitud.
     */
    private void applyChange(ServiceRequest sr) {
        if (sr.getType() == ServiceRequestType.RECIPE_CHANGE) {
            applyRecipeChange(sr);
        }
        // RESTOCK_REQUEST, SPECIAL_DISCOUNT, PRICE_ADJUSTMENT → implementar cuando se necesiten
    }

    private void applyRecipeChange(ServiceRequest sr) {
        if (sr.getEntityId() == null) {
            throw new BadRequestException("RECIPE_CHANGE requiere entityId (productId)");
        }
        try {
            List<RecipeItemRequest> items = objectMapper.readValue(
                    sr.getPayload(),
                    new TypeReference<List<RecipeItemRequest>>() {}
            );
            recipeService.saveRecipe(sr.getEntityId(), items);
        } catch (Exception e) {
            throw new BadRequestException("Payload inválido para RECIPE_CHANGE: " + e.getMessage());
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────────

    private ServiceRequest findAndValidatePending(Long requestId) {
        ServiceRequest sr = serviceRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitud no encontrada: " + requestId));
        if (sr.getStatus() != ServiceRequestStatus.PENDING) {
            throw new BadRequestException("La solicitud ya fue procesada (estado: " + sr.getStatus() + ")");
        }
        return sr;
    }

    private ServiceRequestResponse toResponse(ServiceRequest sr) {
        ServiceRequestResponse res = new ServiceRequestResponse();
        res.setId(sr.getId());
        res.setType(sr.getType());
        res.setStatus(sr.getStatus());
        res.setEntityId(sr.getEntityId());
        res.setPayload(sr.getPayload());
        res.setJustification(sr.getJustification());
        res.setAdminComment(sr.getAdminComment());
        res.setRequestedAt(sr.getRequestedAt());
        res.setReviewedAt(sr.getReviewedAt());

        // Requester
        if (sr.getRequestedBy() != null) {
            res.setRequestedById(sr.getRequestedBy().getId());
            res.setRequestedByName(
                sr.getRequestedBy().getPerson() != null
                    ? sr.getRequestedBy().getPerson().getName() + " " + sr.getRequestedBy().getPerson().getLastname()
                    : sr.getRequestedBy().getEmail()
            );
        }

        // Reviewer
        if (sr.getReviewedBy() != null) {
            res.setReviewedById(sr.getReviewedBy().getId());
            res.setReviewedByName(
                sr.getReviewedBy().getPerson() != null
                    ? sr.getReviewedBy().getPerson().getName() + " " + sr.getReviewedBy().getPerson().getLastname()
                    : sr.getReviewedBy().getEmail()
            );
        }

        // Entity name resolution
        resolveEntityName(sr, res);

        return res;
    }

    private void resolveEntityName(ServiceRequest sr, ServiceRequestResponse res) {
        if (sr.getEntityId() == null) return;
        try {
            if (sr.getType() == ServiceRequestType.RECIPE_CHANGE
                    || sr.getType() == ServiceRequestType.PRICE_ADJUSTMENT) {
                productRepository.findById(sr.getEntityId())
                        .ifPresent(p -> res.setEntityName(p.getName()));
            }
            // Para otros tipos, agregar resolución aquí
        } catch (Exception ignored) { /* silencioso */ }
    }
}
