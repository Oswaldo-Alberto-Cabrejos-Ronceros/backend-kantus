package com.kantus.kantusbackend.security.passwordreset.repository;

import com.kantus.kantusbackend.security.passwordreset.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    /**
     * Busca el token más reciente válido (no usado, no expirado) para un email.
     * Se usa para verificar el código enviado.
     */
    @Query("""
        SELECT t FROM PasswordResetToken t
        WHERE t.email = :email
          AND t.used = false
          AND t.expiresAt > :now
        ORDER BY t.createdAt DESC
        """)
    Optional<PasswordResetToken> findActiveByEmail(
            @Param("email") String email,
            @Param("now") LocalDateTime now);

    /**
     * Cuenta cuántas solicitudes se han hecho para un email desde un momento dado.
     * Usado para rate-limiting: máximo N solicitudes en ventana de tiempo.
     */
    @Query("SELECT COUNT(t) FROM PasswordResetToken t WHERE t.email = :email AND t.createdAt > :since")
    long countRecentByEmail(@Param("email") String email, @Param("since") LocalDateTime since);

    /**
     * Invalida todos los tokens activos de un email antes de generar uno nuevo.
     * Garantiza que solo exista un token válido por vez.
     */
    @Modifying
    @Transactional
    @Query("UPDATE PasswordResetToken t SET t.used = true WHERE t.email = :email AND t.used = false")
    void invalidateAllForEmail(@Param("email") String email);

    /**
     * Limpieza programada: elimina tokens vencidos más de 24h para no inflar la tabla.
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM PasswordResetToken t WHERE t.expiresAt < :cutoff")
    void deleteExpiredBefore(@Param("cutoff") LocalDateTime cutoff);
}
