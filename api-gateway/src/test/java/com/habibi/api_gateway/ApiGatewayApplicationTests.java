package com.habibi.api_gateway;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.habibi.api_gateway.filter.JwtAuthenticationFilter;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;

@SpringBootTest(properties = {
    "eureka.client.enabled=false"
})
class ApiGatewayApplicationTests {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Value("${jwt.secret}")
    private String secret;

    @Test
    void testJwtFilterBlocksProtectedWithoutTokenAndAllowsValidToken() throws Exception {
        // 1. /api/auth/login harus diizinkan tanpa token
        MockHttpServletRequest authReq = new MockHttpServletRequest("POST", "/api/auth/login");
        MockHttpServletResponse authResp = new MockHttpServletResponse();
        AtomicBoolean authPassed = new AtomicBoolean(false);
        jwtAuthenticationFilter.doFilter(authReq, authResp, (req, res) -> authPassed.set(true));
        assertThat(authPassed.get()).isTrue();

        // 2. /api/produk tanpa token harus ditolak (401)
        MockHttpServletRequest noTokenReq = new MockHttpServletRequest("GET", "/api/produk");
        MockHttpServletResponse noTokenResp = new MockHttpServletResponse();
        AtomicBoolean noTokenPassed = new AtomicBoolean(false);
        jwtAuthenticationFilter.doFilter(noTokenReq, noTokenResp, (req, res) -> noTokenPassed.set(true));
        assertThat(noTokenPassed.get()).isFalse();
        assertThat(noTokenResp.getStatus()).isEqualTo(401);

        // 3. /api/produk dengan token valid harus diteruskan + menyertakan header X-Auth-Username & X-Auth-Role
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        String validToken = Jwts.builder()
                .subject("budi123")
                .claim("role", "ADMIN")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(key)
                .compact();

        MockHttpServletRequest validReq = new MockHttpServletRequest("GET", "/api/produk");
        validReq.addHeader("Authorization", "Bearer " + validToken);
        MockHttpServletResponse validResp = new MockHttpServletResponse();
        AtomicBoolean validPassed = new AtomicBoolean(false);

        FilterChain chain = (req, res) -> {
            validPassed.set(true);
            HttpServletRequest httpReq = (HttpServletRequest) req;
            assertThat(httpReq.getHeader("X-Auth-Username")).isEqualTo("budi123");
            assertThat(httpReq.getHeader("X-Auth-Role")).isEqualTo("ADMIN");
        };

        jwtAuthenticationFilter.doFilter(validReq, validResp, chain);
        assertThat(validPassed.get()).isTrue();
    }
}
