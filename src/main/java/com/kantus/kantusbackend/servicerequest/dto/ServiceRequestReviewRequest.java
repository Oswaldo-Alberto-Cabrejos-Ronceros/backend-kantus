package com.kantus.kantusbackend.servicerequest.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ServiceRequestReviewRequest {

    /** Comentario opcional del admin al aprobar o rechazar */
    private String adminComment;
}
