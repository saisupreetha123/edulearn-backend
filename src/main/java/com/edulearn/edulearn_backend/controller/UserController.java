package com.edulearn.edulearn_backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.edulearn.edulearn_backend.model.User;
import com.edulearn.edulearn_backend.service.UserService;

import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {

    @Autowired
    private UserService userService;

    // ── POST /api/signup ──────────────────────────────────────────────────────
    @PostMapping("/api/signup")
    public ResponseEntity<Map<String, Object>> signup(@RequestBody Map<String, String> body) {
        String name     = body.get("name");
        String email    = body.get("email");
        String password = body.get("password");
        String role     = body.get("role");

        // Server-side validation
        if (name == null || name.trim().isEmpty()) {
            return error(HttpStatus.BAD_REQUEST, "Full name is required.");
        }
        if (email == null || !email.matches("^[a-zA-Z0-9._%+\\-]+@gmail\\.com$")) {
            return error(HttpStatus.BAD_REQUEST, "A valid Gmail address is required.");
        }
        if (password == null || password.length() < 6) {
            return error(HttpStatus.BAD_REQUEST, "Password must be at least 6 characters.");
        }
        if (role == null || (!role.equals("student") && !role.equals("educator"))) {
            return error(HttpStatus.BAD_REQUEST, "Role must be student or educator.");
        }

        // Duplicate email check
        if (userService.emailExists(email.toLowerCase())) {
            return error(HttpStatus.CONFLICT, "An account with this email already exists.");
        }

        User user = new User();
        user.setName(name.trim());
        user.setEmail(email.toLowerCase());
        user.setPassword(password);   // UserService hashes this
        user.setRole(role);
        user.setAvatar("");

        User saved = userService.createUser(user);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Account created successfully.");
        response.put("user", safeUser(saved));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ── POST /api/login ───────────────────────────────────────────────────────
    @PostMapping("/api/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String email    = body.get("email");
        String password = body.get("password");

        if (email == null || !email.matches("^[a-zA-Z0-9._%+\\-]+@gmail\\.com$")) {
            return error(HttpStatus.BAD_REQUEST, "A valid Gmail address is required.");
        }
        if (password == null || password.isEmpty()) {
            return error(HttpStatus.BAD_REQUEST, "Password is required.");
        }

        User authenticated = userService.authenticateUser(email.toLowerCase(), password);
        if (authenticated == null) {
            return error(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Login successful.");
        response.put("user", safeUser(authenticated));
        return ResponseEntity.ok(response);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Returns a password-free user map safe to send to the client. */
    private Map<String, Object> safeUser(User user) {
        Map<String, Object> u = new HashMap<>();
        u.put("id",     String.valueOf(user.getId()));
        u.put("name",   user.getName());
        u.put("email",  user.getEmail());
        u.put("role",   user.getRole());
        u.put("avatar", user.getAvatar());
        return u;
    }

    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}
