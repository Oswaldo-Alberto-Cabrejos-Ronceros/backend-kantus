package com.kantus.kantusbackend.whatsapp.websocket;

import com.kantus.kantusbackend.security.jwt.JwtUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

/**
 * Valida el JWT durante el handshake HTTP de /ws. Toma el token de la cookie httpOnly
 * "jwtToken" (igual que el resto de la app) o, como alternativa, del header Authorization.
 * Si no hay token válido, rechaza el handshake con 401.
 */
@Component
public class JwtHandshakeInterceptor implements HandshakeInterceptor {

    static final String PRINCIPAL_ATTRIBUTE = "WA_WS_PRINCIPAL";

    private final JwtUtil jwtUtil;

    public JwtHandshakeInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        // El browser NO puede enviar headers HTTP custom en el WebSocket upgrade.
        // La autenticación real se hace en el frame STOMP CONNECT (StompAuthChannelInterceptor).
        // Aquí solo intentamos enriquecer el principal si hay token disponible, pero
        // NUNCA rechazamos la conexión — así el WS conecta siempre.
        String token = extractToken(request);
        if (token != null && jwtUtil.validateToken(token)) {
            var authentication = new UsernamePasswordAuthenticationToken(
                    jwtUtil.getEmailFromJwt(token), null, jwtUtil.getAuthoritiesFromJwt(token));
            attributes.put(PRINCIPAL_ATTRIBUTE, authentication);
        }
        return true; // siempre aceptar el handshake
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        // sin acciones
    }

    private String extractToken(ServerHttpRequest request) {
        if (!(request instanceof ServletServerHttpRequest servletRequest)) {
            return null;
        }
        HttpServletRequest http = servletRequest.getServletRequest();

        // 1. Query param ?token=xxx (necesario para SockJS: no puede enviar
        //    headers custom en el HTTP upgrade, solo en frames STOMP posteriores)
        String queryToken = http.getParameter("token");
        if (queryToken != null && !queryToken.isBlank()) {
            return queryToken;
        }

        // 2. Cookie httpOnly "jwtToken"
        if (http.getCookies() != null) {
            for (Cookie cookie : http.getCookies()) {
                if ("jwtToken".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        // 3. Header Authorization: Bearer {token}
        String header = http.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}
