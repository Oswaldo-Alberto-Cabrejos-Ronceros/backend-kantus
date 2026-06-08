package com.kantus.kantusbackend.whatsapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SendMessageRequest {

    @NotBlank(message = "El contenido no puede estar vacío")
    @Size(max = 4096, message = "El mensaje no puede superar los 4096 caracteres")
    private String content;
}
