package com.kantus.kantusbackend.security.session.service;


import com.kantus.kantusbackend.security.session.entity.CustomUserDetails;
import com.kantus.kantusbackend.user.entity.User;
import com.kantus.kantusbackend.user.enums.UserRole;
import com.kantus.kantusbackend.user.service.IUserService;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService {
    private final IUserService userService;

    @Autowired
    public UserDetailsServiceImpl(IUserService userService) {
        this.userService = userService;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        try {

            log.debug("Buscando usuario con correo: {}", username);
            User usuario = userService.getUserByEmailForAuth(username);

            log.debug("Usuario encontrado: ID={}, Correo={}", usuario.getId(), usuario.getEmail());

            // Validaciones detalladas
            if (usuario.getEmail() == null || usuario.getEmail().isEmpty()) {
                log.error("El correo del usuario es nulo o vacío");
                throw new IllegalStateException("El correo del usuario no puede ser nulo o vacío");
            }

            if (usuario.getPassword() == null || usuario.getPassword().isEmpty()) {
                log.error("La contraseña del usuario es nula o vacía. ID Usuario: {}", usuario.getId());
                throw new IllegalStateException("La contraseña del usuario no puede ser nula o vacía");
            }

            if (!usuario.getStatus()) {
                log.error("Usuario inactivo. ID: {}", usuario.getId());
                throw new UsernameNotFoundException("Usuario inactivo");
            }

            if (usuario.getRole() == null) {
                log.error("Usuario no tiene rol asignado. ID: {}", usuario.getId());
                throw new IllegalStateException("Usuario no tiene rol asignado");
            }

            UserRole rol = usuario.getRole();

            log.debug("Creando UserDetails para usuario {} con rol {}", usuario.getEmail(), rol);
            return new CustomUserDetails(
                    usuario.getId(),
                    usuario.getEmail(),
                    usuario.getPassword(),
                    List.of(new SimpleGrantedAuthority("ROLE_" + rol)));
        } catch (Exception e) {
            log.error("Error en loadUserByUsername para usuario: {}", username, e);
            throw e;
        }
    }
}
