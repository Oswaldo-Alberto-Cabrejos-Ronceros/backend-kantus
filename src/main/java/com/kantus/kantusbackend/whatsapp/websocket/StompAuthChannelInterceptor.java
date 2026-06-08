package com.kantus.kantusbackend.whatsapp.websocket;

import com.kantus.kantusbackend.security.jwt.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Autentica el usuario en el frame STOMP CONNECT.
 * El browser no puede enviar headers HTTP custom en el WebSocket upgrade,
 * pero sí puede enviar headers en el frame STOMP CONNECT, que viaja
 * dentro del WebSocket ya establecido.
 *
 * El frontend envía: connectHeaders: { Authorization: "Bearer {token}" }
 */
@Component
public class StompAuthChannelInterceptor implements ChannelInterceptor {

    private static final Logger log = LoggerFactory.getLogger(StompAuthChannelInterceptor.class);
    private final JwtUtil jwtUtil;

    public StompAuthChannelInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor == null || accessor.getCommand() != StompCommand.CONNECT) {
            return message;
        }

        String authHeader = accessor.getFirstNativeHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                if (jwtUtil.validateToken(token)) {
                    var auth = new UsernamePasswordAuthenticationToken(
                            jwtUtil.getEmailFromJwt(token),
                            null,
                            jwtUtil.getAuthoritiesFromJwt(token));
                    accessor.setUser(auth);
                    log.debug("[WS] STOMP CONNECT autenticado: {}", auth.getName());
                }
            } catch (Exception e) {
                log.warn("[WS] Token inválido en STOMP CONNECT: {}", e.getMessage());
            }
        }

        return message;
    }
}
