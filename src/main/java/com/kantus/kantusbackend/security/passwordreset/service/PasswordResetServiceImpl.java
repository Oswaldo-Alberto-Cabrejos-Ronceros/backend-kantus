package com.kantus.kantusbackend.security.passwordreset.service;

import com.kantus.kantusbackend.config.exception.BadRequestException;
import com.kantus.kantusbackend.security.passwordreset.entity.PasswordResetToken;
import com.kantus.kantusbackend.security.passwordreset.repository.PasswordResetTokenRepository;
import com.kantus.kantusbackend.user.entity.User;
import com.kantus.kantusbackend.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;

/**
 * Buenas prácticas de seguridad aplicadas:
 *
 * 1. Respuesta genérica  – requestReset() no revela si el email existe en la BD.
 * 2. Código seguro       – SecureRandom, nunca Math.random().
 * 3. Hash en BD          – SHA-256 del código; nunca texto plano.
 * 4. Comparación segura  – MessageDigest.isEqual() (constant-time) para evitar timing attacks.
 * 5. Token single-use    – El token se invalida tras el primer uso exitoso.
 * 6. Expiración corta    – 10 minutos (configurable).
 * 7. Invalidación previa – Al pedir nuevo código se invalidan los anteriores del mismo email.
 * 8. Rate limiting       – Máximo 3 solicitudes por email en ventana de 15 minutos.
 * 9. Anti-brute-force    – Después de 5 intentos fallidos el token se invalida.
 * 10.Limpieza automática – @Scheduled elimina tokens vencidos cada hora.
 */
@Service
public class PasswordResetServiceImpl implements IPasswordResetService {

    private static final Logger log = LoggerFactory.getLogger(PasswordResetServiceImpl.class);

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int RATE_LIMIT_WINDOW_MINUTES = 15;

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final IEmailService emailService;

    @Value("${app.password-reset.expiration-minutes}")
    private int expirationMinutes;

    @Value("${app.password-reset.max-attempts}")
    private int maxRequestsPerWindow;

    public PasswordResetServiceImpl(
            PasswordResetTokenRepository tokenRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            IEmailService emailService) {
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    // ── Paso 1: solicitar código ──────────────────────────────────────────────

    @Override
    @Transactional
    public void requestReset(String email, String ipAddress) {
        String normalizedEmail = email.toLowerCase().trim();

        // Rate limiting – no más de N solicitudes en ventana de tiempo
        LocalDateTime windowStart = LocalDateTime.now().minusMinutes(RATE_LIMIT_WINDOW_MINUTES);
        long recentCount = tokenRepository.countRecentByEmail(normalizedEmail, windowStart);
        if (recentCount >= maxRequestsPerWindow) {
            // Loguear pero respuesta genérica al cliente
            log.warn("Rate limit alcanzado para email {} desde IP {}", normalizedEmail, ipAddress);
            // No lanzamos excepción: siempre respuesta genérica
            return;
        }

        // Buscar el usuario – si no existe, salimos silenciosamente (no revelamos información)
        Optional<User> userOpt = userRepository.findByEmail(normalizedEmail);
        if (userOpt.isEmpty()) {
            log.info("Solicitud de reset para email no registrado: {} (IP: {})", normalizedEmail, ipAddress);
            return; // respuesta genérica: el caller no sabe si el email existe
        }
        User user = userOpt.get();
        if (Boolean.FALSE.equals(user.getStatus())) {
            log.info("Solicitud de reset para usuario inactivo: {} (IP: {})", normalizedEmail, ipAddress);
            return;
        }

        // Invalidar tokens previos del email
        tokenRepository.invalidateAllForEmail(normalizedEmail);

        // Generar código seguro de 6 dígitos
        String plainCode = generateSecureCode();
        String codeHash  = hashCode(plainCode);

        // Persistir el token
        PasswordResetToken token = new PasswordResetToken();
        token.setEmail(normalizedEmail);
        token.setCodeHash(codeHash);
        token.setExpiresAt(LocalDateTime.now().plusMinutes(expirationMinutes));
        token.setIpAddress(ipAddress);
        tokenRepository.save(token);

        // Enviar correo de forma asíncrona
        String recipientName = user.getPerson() != null ? user.getPerson().getName() : normalizedEmail;
        emailService.sendPasswordResetCode(normalizedEmail, recipientName, plainCode);

        log.info("Código de recuperación generado para {} (IP: {})", normalizedEmail, ipAddress);
    }

    // ── Paso 2: verificar código y cambiar contraseña ─────────────────────────

    @Override
    @Transactional
    public void resetPassword(String email, String code, String newPassword) {
        String normalizedEmail = email.toLowerCase().trim();

        // Buscar token activo
        PasswordResetToken token = tokenRepository
                .findActiveByEmail(normalizedEmail, LocalDateTime.now())
                .orElseThrow(() -> new BadRequestException("Código inválido o expirado"));

        // Verificar código con comparación constant-time (anti timing attack)
        String inputHash = hashCode(code.trim());
        boolean codesMatch = constantTimeEquals(token.getCodeHash(), inputHash);

        if (!codesMatch) {
            // Incrementar intentos fallidos
            token.setAttempts(token.getAttempts() + 1);
            if (token.getAttempts() >= MAX_FAILED_ATTEMPTS) {
                token.setUsed(true); // bloquear tras MAX intentos
                log.warn("Token bloqueado por {} intentos fallidos: email={}", MAX_FAILED_ATTEMPTS, normalizedEmail);
            }
            tokenRepository.save(token);
            throw new BadRequestException("Código inválido o expirado");
        }

        // Cambiar contraseña
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BadRequestException("Código inválido o expirado"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // Invalidar el token (single-use)
        token.setUsed(true);
        tokenRepository.save(token);

        log.info("Contraseña restablecida exitosamente para: {}", normalizedEmail);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Genera un código de 6 dígitos usando SecureRandom */
    private String generateSecureCode() {
        SecureRandom random = new SecureRandom();
        int code = 100000 + random.nextInt(900000); // [100000, 999999]
        return String.valueOf(code);
    }

    /** SHA-256 del código → Base64URL */
    private String hashCode(String code) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(code.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    /**
     * Comparación en tiempo constante para evitar timing attacks.
     * MessageDigest.isEqual es constant-time desde Java 6.
     */
    private boolean constantTimeEquals(String a, String b) {
        return MessageDigest.isEqual(
                a.getBytes(StandardCharsets.UTF_8),
                b.getBytes(StandardCharsets.UTF_8)
        );
    }

    /** Limpieza automática de tokens vencidos (cada hora) */
    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void cleanupExpiredTokens() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(1);
        tokenRepository.deleteExpiredBefore(cutoff);
        log.debug("Limpieza de tokens de reset ejecutada");
    }
}
