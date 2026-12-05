package com.hitorro.haassistant.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;

/**
 * Cross-origin access to /api/** is denied unless the origin is listed in
 * {@code haassistant.security.allowed-origins} (CSV, env HAASSISTANT_ALLOWED_ORIGINS).
 * The default is empty: same-origin only (the vite dev proxy is same-origin).
 * Wildcards are never accepted.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Value("${haassistant.security.allowed-origins:}")
    private String allowedOrigins = "";

    static String[] parseOrigins(String csv) {
        if (csv == null) return new String[0];
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty() && !s.contains("*"))
                .toArray(String[]::new);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        String[] origins = parseOrigins(allowedOrigins);
        if (origins.length == 0) return;
        registry.addMapping("/api/**")
                .allowedOrigins(origins)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("Authorization", "Content-Type");
    }
}
