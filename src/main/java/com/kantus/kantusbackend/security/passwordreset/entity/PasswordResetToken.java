package com.kantus.kantusbackend.security.passwordreset.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Almacena tokens de recuperación de contraseña.
 *
 * Buenas prácticas aplicadas:
 * - Se guarda el HASH (SHA-256) del código, nunca el código en texto plano.
 * - Expiración corta (10 minutos por defecto).
 * - Campo `used` para invalidar el token tras el primer uso (single-use).
 * - Campo `attempts` para bloquear tras 5 intentos fallidos (anti-brute-force).
 * - Campo `ipAddress` para auditoría.
 */
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "password_reset_tokens",
       indexes = {
           @Index(name = "idx_prt_email", columnList = "email"),
           @Index(name = "idx_prt_expires", columnList = "expires_at")
       })
public class PasswordResetToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Email normalizado (lowercase, trimmed) del usuario solicitante */
    @Column(nullable = false, length = 320)
    private String email;

    /**
     * SHA-256 del código de 6 dígitos enviado al correo.
     * Nunca se almacena el código en texto plano.
     */
    @Column(name = "code_hash", nullable = false, length = 64)
    private String codeHash;

    /** Fecha/hora en que este token expira (requestedAt + N minutos) */
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    /**
     * true = ya fue utilizado para cambiar la contraseña.
     * Un token usado es inválido aunque no haya expirado.
     */
    @Column(nullable = false)
    private boolean used = false;

    /**
     * Número de intentos de verificación fallidos.
     * Al llegar a 5 el token se marca como usado para evitar brute-force.
     */
    @Column(nullable = false)
    private int attempts = 0;

    /** Cuándo se creó la solicitud */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    /** IP de quien hizo la solicitud (para auditoría) */
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(this.expiresAt);
    }

    public boolean isValid() {
        return !used && !isExpired();
    }
}
