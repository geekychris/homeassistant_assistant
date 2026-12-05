package com.hitorro.haassistant.api;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CorsOriginsTest {
    @Test
    void wildcardsAndBlanksAreDropped() {
        assertThat(CorsConfig.parseOrigins("*, ,https://a.example,https://*.b")).containsExactly("https://a.example");
        assertThat(CorsConfig.parseOrigins(null)).isEmpty();
        assertThat(CorsConfig.parseOrigins("")).isEmpty();
    }
}
