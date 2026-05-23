package com.kantus.kantusbackend.security.auth.controller;

import com.kantus.kantusbackend.security.auth.dto.AuthRequest;
import com.kantus.kantusbackend.security.auth.dto.AuthResponse;
import com.kantus.kantusbackend.security.auth.service.IAuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

// Future: /api/v1/auth
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final IAuthService authService;

    @Autowired
    public AuthController(IAuthService authService) {
        this.authService = authService;
    }

    private void addCookie(HttpServletResponse response, String name, String value, int duration) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(true);
        cookie.setAttribute("SameSite", "None");
        cookie.setSecure(true); // en produccion ira en true al trabajar en https
        cookie.setPath("/");
        cookie.setMaxAge(duration);
        response.addCookie(cookie);
    }

    private void deleteCookie(HttpServletResponse response, String name) {
        Cookie cookie = new Cookie(name, "");
        cookie.setHttpOnly(true);
        cookie.setAttribute("SameSite", "None");
        cookie.setSecure(true); // en produccion ira en true al trabajar en https
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest request, HttpServletResponse response) {
        try {
            AuthResponse authResponse = authService.login(request);
            addCookie(response, "jwtToken", authResponse.getToken(), 3600);
            addCookie(response, "refreshToken", authResponse.getRefreshToken(), 432000);
            
            authResponse.setToken(null);
            authResponse.setRefreshToken(null);
            return ResponseEntity.ok(authResponse);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(HttpServletRequest request, HttpServletResponse response) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Sin cookies"));
        }
        Optional<Cookie> refreshTokenCookie = Arrays.stream(cookies)
                .filter(c -> c.getName().equals("refreshToken"))
                .findFirst();
        if (refreshTokenCookie.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Refresh token no encontrado"));
        }

        try {
            String newAccessToken = authService.refreshToken(refreshTokenCookie.get().getValue());
            addCookie(response, "jwtToken", newAccessToken, 3600);
            return ResponseEntity.ok(Map.of("Message", "Token refrescado correctamente"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response){
        deleteCookie(response, "jwtToken");
        deleteCookie(response, "refreshToken");
        return ResponseEntity.ok(Map.of("Message", "Sesión cerrada"));
    }
}
