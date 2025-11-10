package com.example.ecomadmin.auth;

import com.example.ecomadmin.config.JwtService;
import com.example.ecomadmin.user.Role;
import com.example.ecomadmin.user.User;
import com.example.ecomadmin.user.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    // Constructor injection (no Lombok)
    public AuthController(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        if (users.findByEmail(req.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "EMAIL_TAKEN"));
        }

        User user = User.builder()
            .email(req.getEmail())
            .fullName(req.getFullName())
            .password(encoder.encode(req.getPassword()))
            .role(Role.ADMIN)
            .build();

        user = users.save(user);

        String token = jwt.generate(user.getEmail(), Map.of("role", user.getRole().name()));
        return ResponseEntity.ok(authResponse(token, user));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        User user = users.findByEmail(req.getEmail()).orElse(null);
        if (user == null || !encoder.matches(req.getPassword(), user.getPassword())) {
            return ResponseEntity.status(401).body(Map.of("error", "INVALID_CREDENTIALS"));
        }

        String token = jwt.generate(user.getEmail(), Map.of("role", user.getRole().name()));
        return ResponseEntity.ok(authResponse(token, user));
    }

    private Map<String, Object> authResponse(String accessToken, User user) {
        Map<String, Object> u = new HashMap<>();
        u.put("id", user.getId());
        u.put("email", user.getEmail());
        u.put("role", user.getRole().name());
        u.put("fullName", user.getFullName());

        Map<String, Object> body = new HashMap<>();
        body.put("accessToken", accessToken);
        body.put("user", u);
        return body;
    }

    public static class RegisterRequest {
        @Email
        @NotBlank
        private String email;
        @NotBlank
        private String password;
        private String fullName;

        public RegisterRequest() {
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
        }
    }

    public static class LoginRequest {
        @Email
        @NotBlank
        private String email;
        @NotBlank
        private String password;

        public LoginRequest() {
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
