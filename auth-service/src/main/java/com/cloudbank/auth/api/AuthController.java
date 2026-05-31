package com.cloudbank.auth.api;

import com.cloudbank.common.dto.ApiResponse;
import com.cloudbank.common.security.JwtSupport;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final PasswordEncoder passwordEncoder;
    private final String jwtSecret;

    public AuthController(PasswordEncoder passwordEncoder, @Value("${banking.jwt.secret}") String jwtSecret) {
        this.passwordEncoder = passwordEncoder;
        this.jwtSecret = jwtSecret;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<TokenResponse>> login(@RequestBody LoginRequest request) {
        Map<String, String> users = Map.of(
                "admin@cloudbank.dev", passwordEncoder.encode("Admin@123"),
                "customer@cloudbank.dev", passwordEncoder.encode("Customer@123")
        );
        if (!users.containsKey(request.email()) || !passwordEncoder.matches(request.password(), users.get(request.email()))) {
            return ResponseEntity.status(401).body(ApiResponse.ok("Invalid credentials", null));
        }
        String role = request.email().startsWith("admin") ? "ADMIN" : "CUSTOMER";
        String token = JwtSupport.createToken(request.email(), role, jwtSecret, 3600);
        return ResponseEntity.ok(ApiResponse.ok("Authenticated", new TokenResponse(token, "Bearer", 3600)));
    }

    public record LoginRequest(String email, String password) {
    }

    public record TokenResponse(String accessToken, String tokenType, long expiresInSeconds) {
    }
}
