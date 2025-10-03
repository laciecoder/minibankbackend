package com.citibank.minibank.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(@NonNull CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(
                    "http://localhost:3000",      // React default
                    "http://localhost:4200",      // Angular default
                    "http://localhost:5173",      // Vite default
                    "http://localhost:8081",      // Alternative frontend port
                    "http://127.0.0.1:3000",      // Alternative localhost
                    "http://127.0.0.1:5173"       // Alternative Vite
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}