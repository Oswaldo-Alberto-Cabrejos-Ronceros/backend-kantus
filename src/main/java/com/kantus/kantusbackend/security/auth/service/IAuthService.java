package com.kantus.kantusbackend.security.auth.service;

import com.kantus.kantusbackend.security.auth.dto.AuthRequest;
import com.kantus.kantusbackend.security.auth.dto.AuthResponse;

public interface IAuthService {
    AuthResponse login(AuthRequest request);
    String refreshToken(String token);
}
