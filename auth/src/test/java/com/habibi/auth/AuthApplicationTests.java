package com.habibi.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.habibi.auth.controller.AuthController;
import com.habibi.auth.dto.AuthResponse;
import com.habibi.auth.dto.LoginRequest;
import com.habibi.auth.dto.RegisterRequest;
import com.habibi.auth.security.JwtUtil;

import io.jsonwebtoken.Claims;

@SpringBootTest(properties = {
    "eureka.client.enabled=false"
})
class AuthApplicationTests {

    @Autowired
    private AuthController authController;

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    void testRegisterLoginSuccessAndFailedLogin() {
        // 1. Register user
        RegisterRequest reg = new RegisterRequest("budi123", "password123", "ADMIN");
        ResponseEntity<AuthResponse> regResp = authController.register(reg);
        assertThat(regResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(regResp.getBody().getMessage()).isEqualTo("Register berhasil untuk user: budi123");
        assertThat(regResp.getBody().getToken()).isNull();

        // 2. Login gagal (password salah) -> token harus null & status 401
        LoginRequest badLogin = new LoginRequest("budi123", "wrongpass");
        ResponseEntity<AuthResponse> badResp = authController.login(badLogin);
        assertThat(badResp.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(badResp.getBody().getToken()).isNull();

        // 3. Login berhasil -> token dihasilkan dengan claims sesuai
        LoginRequest login = new LoginRequest("budi123", "password123");
        ResponseEntity<AuthResponse> loginResp = authController.login(login);
        assertThat(loginResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(loginResp.getBody().getMessage()).isEqualTo("Login berhasil");

        String token = loginResp.getBody().getToken();
        assertThat(token).isNotBlank();
        assertThat(jwtUtil.validateToken(token)).isTrue();

        Claims claims = jwtUtil.extractAllClaims(token);
        assertThat(claims.getSubject()).isEqualTo("budi123");
        assertThat(claims.get("username", String.class)).isEqualTo("budi123");
        assertThat(claims.get("role", String.class)).isEqualTo("ADMIN");
        assertThat(claims.get("tglLogin", String.class)).isNotBlank();
        assertThat(claims.get("ExpireTokenTime", Long.class)).isNotNull();

        // 4. Validate endpoint
        ResponseEntity<Map<String, Object>> valResp = authController.validate("Bearer " + token, null);
        assertThat(valResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(valResp.getBody().get("valid")).isEqualTo(true);
        assertThat(valResp.getBody().get("username")).isEqualTo("budi123");
        assertThat(valResp.getBody().get("role")).isEqualTo("ADMIN");
    }
}
