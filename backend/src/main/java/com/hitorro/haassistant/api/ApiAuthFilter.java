package com.hitorro.haassistant.api;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Bearer-token auth for /api/** and /ws/**. Fail closed: with no token
 * configured ({@code haassistant.security.api-token}, env HAASSISTANT_API_TOKEN)
 * every request is refused, unless the local-dev opt-in
 * {@code haassistant.security.auth-disabled=true} (env HAASSISTANT_AUTH_DISABLED) is set.
 * CORS preflight is left to the CORS layer. Browsers cannot set headers on a
 * WebSocket, so /ws/** also accepts {@code ?token=}.
 */
@Component
public class ApiAuthFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(ApiAuthFilter.class);

    private final String token;
    private final boolean authDisabled;

    public ApiAuthFilter(@Value("${haassistant.security.api-token:}") String token,
                         @Value("${haassistant.security.auth-disabled:false}") boolean authDisabled) {
        this.token = token == null ? "" : token.trim();
        this.authDisabled = authDisabled;
        if (authDisabled) {
            log.warn("API authentication is DISABLED (haassistant.security.auth-disabled=true); local development only");
        } else if (this.token.isEmpty()) {
            log.warn("No haassistant.security.api-token set: all /api and /ws requests will be refused");
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String p = request.getRequestURI();
        return !(p.startsWith("/api/") || p.equals("/api") || p.startsWith("/ws/"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        if (authDisabled || "OPTIONS".equalsIgnoreCase(req.getMethod()) || isAuthorized(req)) {
            chain.doFilter(req, res);
            return;
        }
        res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        res.setHeader("WWW-Authenticate", "Bearer");
        res.setContentType("application/json");
        res.getWriter().write("{\"error\":\"unauthorized\"}");
    }

    private boolean isAuthorized(HttpServletRequest req) {
        if (token.isEmpty()) return false;
        String supplied = null;
        String h = req.getHeader("Authorization");
        if (h != null && h.regionMatches(true, 0, "Bearer ", 0, 7)) {
            supplied = h.substring(7).trim();
        } else if (req.getRequestURI().startsWith("/ws/")) {
            supplied = req.getParameter("token");
        }
        return supplied != null && MessageDigest.isEqual(
                supplied.getBytes(StandardCharsets.UTF_8), token.getBytes(StandardCharsets.UTF_8));
    }
}
