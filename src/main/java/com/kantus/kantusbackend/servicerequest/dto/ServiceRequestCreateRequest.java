package com.kantus.kantusbackend.servicerequest.dto;

import com.kantus.kantusbackend.servicerequest.enums.ServiceRequestType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ServiceRequestCreateRequest {

    @NotNull(message = "El tipo de solicitud es obligatorio")
    private ServiceRequestType type;

    /** ID del recurso afectado (productId para RECIPE_CHANGE, etc.) */
    private Integer entityId;

    /**
     * Payload JSON con los datos propuestos.
     * RECIPE_CHANGE → lista de ingredientes: [{"ingredientId":1,"quantity":0.5},...]
     */
    private String payload;

    @NotBlank(message = "La justificación es obligatoria")
    private String justification;
}
