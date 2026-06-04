package com.kantus.kantusbackend.servicerequest.entity;

import com.kantus.kantusbackend.servicerequest.enums.ServiceRequestStatus;
import com.kantus.kantusbackend.servicerequest.enums.ServiceRequestType;
import com.kantus.kantusbackend.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "service_requests")
public class ServiceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tipo de solicitud (RECIPE_CHANGE, RESTOCK_REQUEST, etc.) */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ServiceRequestType type;

    /** Estado actual del ciclo de vida */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ServiceRequestStatus status = ServiceRequestStatus.PENDING;

    /** Usuario que originó la solicitud (cocinero, mozo, etc.) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_by_id", nullable = false)
    private User requestedBy;

    /**
     * ID del recurso afectado.
     * Para RECIPE_CHANGE → productId.
     * Para RESTOCK_REQUEST → productInventoryId.
     * Para PRICE_ADJUSTMENT → productId.
     */
    @Column(name = "entity_id")
    private Integer entityId;

    /**
     * Payload serializado en JSON con los datos propuestos.
     * RECIPE_CHANGE: [{"ingredientId":1,"quantity":0.5}, ...]
     */
    @Column(name = "payload", columnDefinition = "TEXT")
    private String payload;

    /** Justificación escrita por el solicitante */
    @Column(name = "justification", columnDefinition = "TEXT", nullable = false)
    private String justification;

    /** Comentario del admin al aprobar o rechazar */
    @Column(name = "admin_comment", columnDefinition = "TEXT")
    private String adminComment;

    /** Fecha/hora en que se creó la solicitud */
    @Column(name = "requested_at", nullable = false)
    private LocalDateTime requestedAt = LocalDateTime.now();

    /** Fecha/hora en que el admin la revisó */
    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    /** Admin que aprobó o rechazó */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by_id")
    private User reviewedBy;
}
