package com.fooddelivery.auth_service.controller;

import com.fooddelivery.auth_service.model.LoginRequest;
import com.fooddelivery.auth_service.model.LoginResponse;
import com.fooddelivery.auth_service.model.Role;
import com.fooddelivery.auth_service.model.User;
import com.fooddelivery.auth_service.repository.UserRepository;
import com.fooddelivery.auth_service.service.JwtService;
import com.fooddelivery.auth_service.service.PasswordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;


@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private PasswordService passwordService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    @GetMapping("/test")
    public String test() {
        return "Auth Service is working! 🚀 Time: " + LocalDateTime.now();
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            return ResponseEntity.badRequest().body("Email already exists");
        }


        user.setPassword(passwordService.hashPassword(user.getPassword()));
        user.setCreatedAt(LocalDateTime.now());


        if (user.getRole() == null) {
            user.setRole(Role.USER);
        }

        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully: " + user.getEmail());
    }

    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        System.out.println("🔐 ВХОД НА /api/auth/login");
        System.out.println("📧 Email получено: " + request.getEmail());
        System.out.println("🔑 Password получено: " + (request.getPassword() != null ? "не null" : "null"));
        System.out.println("📄 Полный объект: " + request.toString());

        User user = userRepository.findByEmail(request.getEmail())
                .orElse(null);

        if (user == null) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }

        if (!passwordService.checkPassword(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }


        String roleName = "USER"; // дефолтная роль
        if (user.getRole() != null) {
            roleName = user.getRole().name();
        }

        String token = jwtService.generateToken(user.getEmail(), roleName);
        return ResponseEntity.ok(new LoginResponse(token, Role.valueOf(roleName)));
    }
}