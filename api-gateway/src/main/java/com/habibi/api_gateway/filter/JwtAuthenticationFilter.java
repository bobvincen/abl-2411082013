package com.habibi.api_gateway.filter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Value("${jwt.secret}")
    private String secret;

    private SecretKey getSignKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // Izinkan endpoint auth (register, login, validate) diakses tanpa token
        if (path.startsWith("/api/auth/") || path.equals("/api/auth") || path.startsWith("/actuator")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Endpoint terproteksi (/api/produk/**, /api/pelanggan/**, /api/order/**)
        if (path.startsWith("/api/")) {
            String authHeader = request.getHeader("Authorization");

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                sendUnauthorized(response, "Akses ditolak: Header Authorization Bearer token wajib disertakan");
                return;
            }

            String token = authHeader.substring(7);
            try {
                Claims claims = Jwts.parser()
                        .verifyWith(getSignKey())
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();

                if (claims.getExpiration() == null || claims.getExpiration().before(new Date())) {
                    sendUnauthorized(response, "Akses ditolak: Token JWT sudah kadaluarsa");
                    return;
                }

                String username = claims.getSubject();
                String role = claims.get("role", String.class);

                // Teruskan info user ke service tujuan melalui custom header
                MutableHttpServletRequest wrappedRequest = new MutableHttpServletRequest(request);
                if (username != null) {
                    wrappedRequest.putHeader("X-Auth-Username", username);
                }
                if (role != null) {
                    wrappedRequest.putHeader("X-Auth-Role", role);
                }

                filterChain.doFilter(wrappedRequest, response);
                return;
            } catch (Exception e) {
                sendUnauthorized(response, "Akses ditolak: Token JWT tidak valid (" + e.getMessage() + ")");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private void sendUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        String safeMsg = message.replace("\"", "'");
        response.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"" + safeMsg + "\"}");
    }

    private static class MutableHttpServletRequest extends HttpServletRequestWrapper {
        private final Map<String, String> customHeaders = new HashMap<>();

        public MutableHttpServletRequest(HttpServletRequest request) {
            super(request);
        }

        public void putHeader(String name, String value) {
            this.customHeaders.put(name, value);
        }

        @Override
        public String getHeader(String name) {
            String headerValue = customHeaders.get(name);
            if (headerValue != null) {
                return headerValue;
            }
            return super.getHeader(name);
        }

        @Override
        public Enumeration<String> getHeaderNames() {
            List<String> names = Collections.list(super.getHeaderNames());
            for (String customName : customHeaders.keySet()) {
                if (!names.contains(customName)) {
                    names.add(customName);
                }
            }
            return Collections.enumeration(names);
        }

        @Override
        public Enumeration<String> getHeaders(String name) {
            String headerValue = customHeaders.get(name);
            if (headerValue != null) {
                return Collections.enumeration(Collections.singletonList(headerValue));
            }
            return super.getHeaders(name);
        }
    }
}

