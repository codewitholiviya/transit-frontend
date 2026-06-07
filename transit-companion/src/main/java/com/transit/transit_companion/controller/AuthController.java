package com.transit.transit_companion.controller;

import com.transit.transit_companion.model.User;
import com.transit.transit_companion.repository.UserRepository;
import com.transit.transit_companion.service.EmailService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {
        "http://localhost:5500",
        "http://127.0.0.1:5500"
})
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    @Value("${jwt.secret}")
    private String jwtSecret;

    // SIGNUP
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody Map<String, String> body) {

        String name = body.get("name");
        String email = body.get("email");
        String password = body.get("password");

        if (name == null || name.isEmpty() ||
                email == null || email.isEmpty() ||
                password == null || password.isEmpty()) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Name, email and password are required"
                    ));
        }

        email = email.toLowerCase().trim();

        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Email already registered"
                    ));
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(
                passwordEncoder.encode(password)
        );

        userRepository.save(user);

        return ResponseEntity.ok(
                Map.of(
                        "message", "Account created successfully",
                        "name", user.getName(),
                        "email", user.getEmail()
                )
        );
    }

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody Map<String, String> body) {

        String email = body.get("email");
        String password = body.get("password");

        if (email == null || email.isEmpty() ||
                password == null || password.isEmpty()) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Email and password are required"
                    ));
        }

        Optional<User> userOpt =
                userRepository.findByEmail(
                        email.toLowerCase().trim()
                );

        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Invalid email or password"
                    ));
        }

        User user = userOpt.get();

        if (!passwordEncoder.matches(
                password,
                user.getPassword())) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Invalid email or password"
                    ));
        }

        Key key = Keys.hmacShaKeyFor(
                jwtSecret.getBytes(
                        StandardCharsets.UTF_8
                )
        );

        String token = Jwts.builder()
                .setSubject(user.getEmail())
                .setIssuedAt(new Date())
                .setExpiration(
                        new Date(
                                System.currentTimeMillis()
                                        + 7L * 24 * 60 * 60 * 1000
                        )
                )
                .signWith(
                        key,
                        SignatureAlgorithm.HS256
                )
                .compact();

        return ResponseEntity.ok(
                Map.of(
                        "token", token,
                        "name", user.getName() == null
                                ? ""
                                : user.getName(),
                        "email", user.getEmail(),
                        "message", "Login successful"
                )
        );
    }

    // FORGOT PASSWORD
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(
            @RequestBody Map<String, String> body) {

        String email = body.get("email");

        if (email == null || email.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Email is required"
                    ));
        }

        Optional<User> userOpt =
                userRepository.findByEmail(
                        email.toLowerCase().trim()
                );

        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Email not found"
                    ));
        }

        User user = userOpt.get();

        String token =
                UUID.randomUUID().toString();

        user.setResetToken(token);

        userRepository.save(user);

        emailService.sendResetMail(
                user.getEmail(),
                token
        );

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Reset link sent to your email"
                )
        );
    }

    // RESET PASSWORD
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(
            @RequestBody Map<String, String> body) {

        String token = body.get("token");
        String password = body.get("password");

        if (token == null || token.isEmpty() ||
                password == null || password.isEmpty()) {

            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Token and password are required"
                    ));
        }

        Optional<User> userOpt =
                userRepository.findByResetToken(token);

        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Invalid token"
                    ));
        }

        User user = userOpt.get();

        user.setPassword(
                passwordEncoder.encode(password)
        );

        user.setResetToken(null);

        userRepository.save(user);

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Password updated successfully"
                )
        );
    }
}