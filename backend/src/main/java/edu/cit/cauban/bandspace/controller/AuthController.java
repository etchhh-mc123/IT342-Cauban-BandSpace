package edu.cit.cauban.bandspace.controller;

import edu.cit.cauban.bandspace.dto.LoginRequest;
import edu.cit.cauban.bandspace.dto.RegisterRequest;
import edu.cit.cauban.bandspace.model.User;
import edu.cit.cauban.bandspace.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000") // Best practice: limit to your React port
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            User savedUser = userService.registerUser(request);
            return ResponseEntity.ok("User registered successfully.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            User user = userService.authenticate(request.getEmail(), request.getPassword());
            // Fixed: Changed getName() to getFirstName() to match the updated User model
            return ResponseEntity.ok("Login successful. Welcome, " + user.getFirstName() + "!");
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(e.getMessage());
        }
    }
}