package com.kantus.kantusbackend.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequest {

    @NotBlank
    private String type; // "SALON" or "DELIVERY"

    private Integer tableId; // Required if type is SALON

    // Delivery fields (Required if type is DELIVERY)
    private String customerName;
    private String customerPhone;
    private String customerEmail;
    private String customerDni;
    private String location;
    private String paymentMethod;

    @NotEmpty
    @Valid
    private List<OrderItemRequest> items;
}
