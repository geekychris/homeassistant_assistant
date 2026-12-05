package com.hitorro.haassistant.api;

import org.junit.jupiter.api.Test;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CorsConfigTest {

    /** Exposes the protected registry contents so the real CorsConfig can be inspected. */
    static class InspectableRegistry extends CorsRegistry {
        Map<String, CorsConfiguration> configs() {
            return getCorsConfigurations();
        }
    }

    @Test
    void defaultCorsDoesNotAllowWildcardOrigin() {
        InspectableRegistry registry = new InspectableRegistry();
        new CorsConfig().addCorsMappings(registry);

        CorsConfiguration api = registry.configs().get("/api/**");
        if (api == null) {
            return; // no CORS mapping at all is also safe by default
        }
        assertThat(api.getAllowedOriginPatterns()).doesNotContain("*");
        assertThat(api.getAllowedOrigins()).doesNotContain("*");
    }
}
