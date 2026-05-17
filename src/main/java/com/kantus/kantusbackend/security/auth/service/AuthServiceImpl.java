package com.kantus.kantusbackend.security.auth.service;

import com.kantus.kantusbackend.security.auth.dto.AuthRequest;
import com.kantus.kantusbackend.security.auth.dto.AuthResponse;
import com.kantus.kantusbackend.security.jwt.JwtUtil;
import com.kantus.kantusbackend.security.session.entity.CustomUserDetails;
import com.kantus.kantusbackend.user.entity.User;
import com.kantus.kantusbackend.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements IAuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    @Autowired
    public AuthServiceImpl(AuthenticationManager authenticationManager,
                           JwtUtil jwtUtil,
                           UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String jwt = jwtUtil.generateAccessToken(userDetails);

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        return new AuthResponse(
                jwt,
                user.getEmail(),
                user.getRole() != null ? user.getRole().name() : null,
                user.getPerson() != null ? user.getPerson().getName() : null,
                user.getPerson() != null ? user.getPerson().getLastname() : null
        );
    }
}
