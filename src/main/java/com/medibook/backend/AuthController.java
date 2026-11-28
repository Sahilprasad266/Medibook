package com.medibook.backend;

import java.util.Map;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public record RegisterRequest(String name, String email, String password) {}
    public record LoginRequest(String email, String password) {}

    private final UserRepository users;
    private final JwtUtil jwt;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthController(UserRepository users, JwtUtil jwt) {
        this.users = users;
        this.jwt = jwt;
    }

    private Map<String, Object> response(User u) {
        return Map.of("id", u.getId(), "name", u.getName(),
                "email", u.getEmail(), "token", jwt.create(u));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        if (req.name() == null || req.name().isBlank()
                || req.email() == null || !req.email().contains("@")
                || req.password() == null || req.password().length() < 6) {
            return ResponseEntity.badRequest()
                    .body("Enter a name, a valid email and a password of 6+ characters");
        }
        String email = req.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            return ResponseEntity.status(409).body("This email is already registered");
        }
        User saved = users.save(new User(req.name().trim(), email,
                encoder.encode(req.password())));
        return ResponseEntity.status(201).body(response(saved));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        if (req.email() == null || req.password() == null) {
            return ResponseEntity.badRequest().body("Enter email and password");
        }
        Optional<User> found = users.findByEmail(req.email().trim().toLowerCase());
        if (found.isEmpty() || !encoder.matches(req.password(), found.get().getPasswordHash())) {
            return ResponseEntity.status(401).body("Wrong email or password");
        }
        return ResponseEntity.ok(response(found.get()));
    }
}