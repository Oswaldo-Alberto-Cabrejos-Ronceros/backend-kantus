package com.kantus.kantusbackend.security.config;


import com.kantus.kantusbackend.security.jwt.JwtAuthFilter;
import com.kantus.kantusbackend.security.jwt.JwtUtil;
import com.kantus.kantusbackend.security.session.service.UserDetailsServiceImpl;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    private final JwtUtil jwtUtil;

    // Origenes permitidos por CORS, separados por coma (variable APP_CORS_ALLOWED_ORIGINS).
    @Value("${app.cors.allowed-origins}")
    private List<String> allowedOrigins;

    @Autowired
    public SecurityConfig(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationProvider authenticationProvider)
            throws Exception {
        http.authenticationProvider(authenticationProvider);
        return http.csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(httpRequest -> {
                    httpRequest
                            // Auth & Swagger/Docs
                            .requestMatchers(
                                    "/api/auth/**",
                                    "/api/auth/forgot-password",
                                    "/api/auth/reset-password",
                                    "/swagger-ui/**",
                                    "/v3/api-docs/**",
                                    "/api-docs/**",
                                    "/swagger-resources/**",
                                    "/webjars/**")
                            .permitAll()
                            // Public GET endpoints
                            .requestMatchers(HttpMethod.GET, "/api/products/**").permitAll()
                            .requestMatchers(HttpMethod.GET, "/api/categories/**").permitAll()
                            .requestMatchers(HttpMethod.GET, "/api/tables/**").permitAll()
                            // Users
                            .requestMatchers(HttpMethod.GET, "/api/users/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.POST, "/api/users/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PATCH, "/api/users/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/api/users/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/api/users/**").hasRole("ADMIN")
                            // Employees
                            .requestMatchers(HttpMethod.GET, "/api/employees/**").hasAnyRole("ADMIN","MOZO", "CAJERO", "COCINERO", "DELIVERY")
                            .requestMatchers(HttpMethod.POST, "/api/employees/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PATCH, "/api/employees/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/api/employees/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/api/employees/**").hasRole("ADMIN")
                            // Suppliers
                            .requestMatchers(HttpMethod.GET, "/api/suppliers/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.POST, "/api/suppliers/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PATCH, "/api/suppliers/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/api/suppliers/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/api/suppliers/**").hasRole("ADMIN")
                            // Recetas — solo ADMIN puede crear/editar/eliminar; COCINERO solo consulta
                            .requestMatchers(HttpMethod.GET,    "/api/recipes/products-with-recipe").hasAnyRole("ADMIN", "COCINERO")
                            .requestMatchers(HttpMethod.GET,    "/api/products/*/recipe").hasAnyRole("ADMIN", "COCINERO")
                            .requestMatchers(HttpMethod.PUT,    "/api/products/*/recipe").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/api/products/*/recipe").hasRole("ADMIN")
                            // Products & Categories
                            .requestMatchers(HttpMethod.POST, "/api/products/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/api/products/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PATCH, "/api/products/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasRole("ADMIN")
                            // Promotions / ofertas — solo ADMIN gestiona; las ofertas activas
                            // se exponen como parte del GET público de productos.
                            .requestMatchers("/api/promotions/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.POST, "/api/categories/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/api/categories/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PATCH, "/api/categories/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/api/categories/**").hasRole("ADMIN")
                            // Tables
                            .requestMatchers(HttpMethod.POST, "/api/tables/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/api/tables/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PATCH, "/api/tables/**").hasAnyRole("ADMIN", "MOZO")
                            .requestMatchers(HttpMethod.DELETE, "/api/tables/**").hasRole("ADMIN")
                            // Inventories — COCINERO necesita GET de insumos para configurar recetas
                            .requestMatchers(HttpMethod.GET, "/api/products-inventory/**").hasAnyRole("ADMIN", "COCINERO")
                            .requestMatchers(HttpMethod.POST, "/api/products-inventory/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PUT, "/api/products-inventory/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PATCH, "/api/products-inventory/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.DELETE, "/api/products-inventory/**").hasRole("ADMIN")
                            .requestMatchers("/api/categories-inventory/**").hasRole("ADMIN")
                            .requestMatchers("/api/inventory-movements/**").hasRole("ADMIN")
                            // Cashboxes - MOZO necesita GET para ver la caja activa al cobrar
                            .requestMatchers(HttpMethod.GET, "/api/cashboxes/**").hasAnyRole("ADMIN", "CAJERO", "MOZO")
                            .requestMatchers(HttpMethod.POST, "/api/cashboxes/**").hasAnyRole("ADMIN", "CAJERO")
                            .requestMatchers(HttpMethod.PATCH, "/api/cashboxes/**").hasAnyRole("ADMIN", "CAJERO")
                            // Sales (DELIVERY puede cobrar entregas)
                            .requestMatchers("/api/sales/**").hasAnyRole("ADMIN", "CAJERO", "MOZO", "DELIVERY")
                            // Comprobantes — las vistas HTML son públicas (el mozo las comparte con el cliente)
                            .requestMatchers(HttpMethod.GET, "/api/comprobantes/*/view").permitAll()
                            .requestMatchers(HttpMethod.GET, "/api/comprobantes/by-order/*/view").permitAll()
                            .requestMatchers("/api/comprobantes/**").hasAnyRole("ADMIN", "CAJERO", "MOZO", "DELIVERY")
                            // Service Requests
                            .requestMatchers(HttpMethod.POST, "/api/service-requests").hasAnyRole("ADMIN", "COCINERO", "MOZO", "CAJERO", "DELIVERY")
                            .requestMatchers(HttpMethod.GET, "/api/service-requests/my").hasAnyRole("ADMIN", "COCINERO", "MOZO", "CAJERO", "DELIVERY")
                            .requestMatchers(HttpMethod.GET, "/api/service-requests/pending").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.GET, "/api/service-requests").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PATCH, "/api/service-requests/*/approve").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.PATCH, "/api/service-requests/*/reject").hasRole("ADMIN")
                            // Dashboard
                            .requestMatchers("/api/dashboard/**").hasAnyRole("ADMIN", "CAJERO")
                            // Orders — POST y GET son públicos (el frontend cliente crea pedidos sin auth)
                            .requestMatchers(HttpMethod.POST, "/api/orders").permitAll()
                            .requestMatchers(HttpMethod.GET, "/api/orders/**").permitAll()
                            // Anular comanda — mozo/cajero/admin (el servicio valida que esté PENDIENTE).
                            .requestMatchers(HttpMethod.PATCH, "/api/orders/*/cancel").hasAnyRole("ADMIN", "MOZO", "CAJERO")
                            // El estado del pedido SOLO lo cambian cocina (preparando/listo) y repartidor (camino/entregado).
                            // Mozo, cajero y admin no pueden modificar estados.
                            .requestMatchers(HttpMethod.PATCH, "/api/orders/*/status").hasAnyRole("COCINERO", "DELIVERY")
                            .requestMatchers("/api/orders/**").hasAnyRole("ADMIN", "MOZO", "CAJERO", "COCINERO", "DELIVERY")
                            // WhatsApp webhook — público (Meta accede sin auth; se valida con verify-token y firma)
                            .requestMatchers("/api/whatsapp/webhook").permitAll()
                            // WebSocket handshake — la autenticación se hace en el handshake (cookie JWT)
                            .requestMatchers("/ws/**").permitAll()
                            // Chat dashboard
                            .requestMatchers("/api/chat/**").hasAnyRole("ADMIN", "CAJERO")
                            // Any other request must be authenticated
                            .anyRequest().authenticated();
                })
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setContentType("application/json");
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.getWriter().write("{\"error\": \"UNAUTHORIZED\"}");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setContentType("application/json");
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.getWriter().write("{\"error\": \"FORBIDDEN\"}");
                        }))
                .addFilterBefore(new JwtAuthFilter(jwtUtil), BasicAuthenticationFilter.class)
                .build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(
            UserDetailsServiceImpl userDetailsServiceImpl) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsServiceImpl);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(allowedOrigins);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Requested-With", "Accept"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
