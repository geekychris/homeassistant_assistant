package com.hitorro.haassistant.api;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

class ApiAuthFilterTest {

    private int status(ApiAuthFilter f, MockHttpServletRequest req) throws Exception {
        MockHttpServletResponse res = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();
        f.doFilter(req, res, chain);
        return chain.getRequest() != null ? 200 : res.getStatus();
    }

    private MockHttpServletRequest get(String uri) {
        MockHttpServletRequest r = new MockHttpServletRequest("POST", uri);
        r.setRequestURI(uri);
        return r;
    }

    @Test
    void unauthenticatedRefused() throws Exception {
        ApiAuthFilter f = new ApiAuthFilter("secret", false);
        assertThat(status(f, get("/api/control"))).isEqualTo(401);
    }

    @Test
    void wrongTokenRefused() throws Exception {
        ApiAuthFilter f = new ApiAuthFilter("secret", false);
        MockHttpServletRequest r = get("/api/control");
        r.addHeader("Authorization", "Bearer nope");
        assertThat(status(f, r)).isEqualTo(401);
    }

    @Test
    void validTokenAllowed() throws Exception {
        ApiAuthFilter f = new ApiAuthFilter("secret", false);
        MockHttpServletRequest r = get("/api/control");
        r.addHeader("Authorization", "Bearer secret");
        assertThat(status(f, r)).isEqualTo(200);
    }

    @Test
    void noTokenConfiguredRefusesEverythingByDefault() throws Exception {
        ApiAuthFilter f = new ApiAuthFilter("", false);
        assertThat(status(f, get("/api/control"))).isEqualTo(401);
        MockHttpServletRequest r = get("/api/control");
        r.addHeader("Authorization", "Bearer ");
        assertThat(status(f, r)).isEqualTo(401);
    }

    @Test
    void explicitOptOutAllows() throws Exception {
        assertThat(status(new ApiAuthFilter("", true), get("/api/control"))).isEqualTo(200);
    }

    @Test
    void websocketAcceptsQueryTokenOnlyOnWsPath() throws Exception {
        ApiAuthFilter f = new ApiAuthFilter("secret", false);
        MockHttpServletRequest ws = get("/ws/ui");
        ws.setParameter("token", "secret");
        assertThat(status(f, ws)).isEqualTo(200);
        MockHttpServletRequest api = get("/api/control");
        api.setParameter("token", "secret");
        assertThat(status(f, api)).isEqualTo(401);
        assertThat(status(f, get("/ws/ui"))).isEqualTo(401);
    }
}
