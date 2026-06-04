package com.kantus.kantusbackend.servicerequest.dto;

import com.kantus.kantusbackend.servicerequest.enums.ServiceRequestStatus;
import com.kantus.kantusbackend.servicerequest.enums.ServiceRequestType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ServiceRequestResponse {

    private Long id;
    private ServiceRequestType type;
    private ServiceRequestStatus status;

    /** ID y nombre del usuario que creó la solicitud */
    private Long requestedById;
    private String requestedByName;

    /** Recurso afectado */
    private Integer entityId;
    /** Nombre legible del recurso (ej. nombre del producto para RECIPE_CHANGE) */
    private String entityName;

    /** JSON con los datos propuestos */
    private String payload;

    private String justification;
    private String adminComment;
    private LocalDateTime requestedAt;
    private LocalDateTime reviewedAt;

    /** Admin que revisó */
    private Long reviewedById;
    private String reviewedByName;
}
