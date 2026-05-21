package com.kantus.kantusbackend.security.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry corsRegistry) {
        //activamos cors para todos los endpoints
        corsRegistry.addMapping("/**")
                .allowedOrigins("http://localhost:3000",
                        "https://localhost:3000",
                        "http://localhost:3001",
                        "https://localhost:3001") //origines permitidos
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH") //metodos permitidos
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
