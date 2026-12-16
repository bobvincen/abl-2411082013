package com.habibi.auth.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.habibi.auth.dto.AuthResponse;
import com.habibi.auth.dto.LoginRequest;
import com.habibi.auth.dto.RegisterRequest;
import com.habibi.auth.entity.User;
import com.habibi.auth.repository.UserRepository;
import com.habibi.auth.security.JwtUtil;

import io.jsonwebtoken.Claims;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public ResponseEntity<AuthResponse> register(RegisterRequest request) {
        if (request.getUsername() == null || request.getUsername().isBlank()
                || request.getPassword() == null || request.getPassword().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new AuthResponse("Username dan password wajib diisi", null));
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new AuthResponse("Username sudah digunakan: " + request.getUsername(), null));
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole() != null && !request.getRole().isBlank() ? request.getRole() : "USER");

        User saved = userRepository.save(user);
        return ResponseEntity.ok(new AuthResponse("Register berhasil untuk user: " + saved.getUsername(), null));
    }

    public ResponseEntity<AuthResponse> login(LoginRequest request) {
        if (request.getUsername() == null || request.getPassword() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthResponse("Username atau password salah", null));
        }

        Optional<User> userOpt = userRepository.findByUsername(request.getUsername());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthResponse("Username tidak ditemukan", null));
        }

        User user = userOpt.get();
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthResponse("Password salah", null));
        }

        String token = jwtUtil.generateToken(user);
        return ResponseEntity.ok(new AuthResponse("Login berhasil", token));
    }

    public ResponseEntity<Map<String, Object>> validateToken(String token) {
        Map<String, Object> result = new HashMap<>();
        if (token == null || token.isBlank() || !jwtUtil.validateToken(token)) {
            result.put("valid", false);
            result.put("message", "Token tidak valid atau sudah kadaluarsa");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(result);
        }

        Claims claims = jwtUtil.extractAllClaims(token);
        result.put("valid", true);
        result.put("username", claims.getSubject());
        result.put("role", claims.get("role", String.class));
        result.put("tglLogin", claims.get("tglLogin", String.class));
        return ResponseEntity.ok(result);
    }
}

