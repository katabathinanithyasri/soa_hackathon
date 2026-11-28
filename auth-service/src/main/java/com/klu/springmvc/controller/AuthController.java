
package com.klu.springmvc.controller;

import java.util.HashMap;
import java.util.Map;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.klu.springmvc.model.User;
import com.klu.springmvc.service.AuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    @Value("${service.internal-key}")
    private String internalKey;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody User user) {

        String result = authService.register(user);

        if (result.equals("Username already exists")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(result);
        }

        if (!result.equals("User registered successfully")) {
            return ResponseEntity.badRequest().body(result);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {

        String token = authService.login(
                user.getUsername(),
                user.getPassword()
        );

        if (token == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid username or password");
        }

        Map<String, String> response = new HashMap<>();
        response.put("message", "Login successful");
        response.put("token", token);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/internal/users/{username}")
    public ResponseEntity<?> getUserForPayment(
            @PathVariable String username,
            @RequestHeader("X-Internal-Key") String key) {

        if (key == null || internalKey == null ||
            !MessageDigest.isEqual(
                key.getBytes(StandardCharsets.UTF_8),
                internalKey.getBytes(StandardCharsets.UTF_8))) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid internal key");
        }

        User user = authService.findUserForPayment(username);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        if (user.getEmail() == null || user.getEmail().isBlank()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Client email not registered");
        }

        Map<String, String> response = new HashMap<>();
        response.put("username", user.getUsername());
        response.put("email", user.getEmail());

        return ResponseEntity.ok(response);
    }
}
