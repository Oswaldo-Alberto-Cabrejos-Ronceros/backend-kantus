package com.kantus.kantusbackend.security.passwordreset.service;

public interface IPasswordResetService {

    /**
     * Inicia el flujo de recuperación.
     * Siempre devuelve una respuesta genérica (no revela si el email existe).
     *
     * @param email     Email ingresado por el usuario
     * @param ipAddress IP de quien hizo la solicitud (para auditoría y rate-limiting)
     */
    void requestReset(String email, String ipAddress);

    /**
     * Verifica el código y cambia la contraseña.
     *
     * @param email       Email del usuario
     * @param code        Código de 6 dígitos enviado por correo
     * @param newPassword Nueva contraseña en texto plano
     */
    void resetPassword(String email, String code, String newPassword);
}
