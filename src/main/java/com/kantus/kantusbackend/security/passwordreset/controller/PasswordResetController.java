package com.kantus.kantusbackend.security.passwordreset.controller;

import com.kantus.kantusbackend.security.passwordreset.dto.ForgotPasswordRequest;
import com.kantus.kantusbackend.security.passwordreset.dto.ResetPasswordRequest;
import com.kantus.kantusbackend.security.passwordreset.service.IPasswordResetService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class PasswordResetController {

    private final IPasswordResetService passwordResetService;

    public PasswordResetController(IPasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    /**
     * Paso 1 – Solicitar código de recuperación.
     *
     * Siempre devuelve 200 con el mismo mensaje, independientemente de si el email
     * existe o no. Esto evita la enumeración de usuarios (user enumeration attack).
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(
            @RequestBody @Valid ForgotPasswordRequest request,
            HttpServletRequest httpRequest) {

        String ipAddress = getClientIp(httpRequest);
        passwordResetService.requestReset(request.getEmail(), ipAddress);

        // Respuesta siempre genérica
        return ResponseEntity.ok(Map.of(
            "message", "Si el correo está registrado, recibirás un código en los próximos minutos."
        ));
    }

    /**
     * Paso 2 – Verificar código y establecer nueva contraseña.
     */
    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(
            @RequestBody @Valid ResetPasswordRequest request) {

        passwordResetService.resetPassword(
            request.getEmail(),
            request.getCode(),
            request.getNewPassword()
        );

        return ResponseEntity.ok(Map.of(
            "message", "Contraseña restablecida correctamente. Ya puedes iniciar sesión."
        ));
    }

    /** Extrae la IP real del cliente (detrás de proxies/load balancers) */
    private String getClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp;
        }
        return request.getRemoteAddr();
    }
}
