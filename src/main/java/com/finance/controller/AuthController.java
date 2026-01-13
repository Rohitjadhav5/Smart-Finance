package com.finance.controller;

import com.finance.dto.ApiResponse;
import com.finance.dto.UserRequest;
import com.finance.exception.FinanceException;
import com.finance.model.User;
import com.finance.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for user authentication.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService = new UserService();

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<User>> register(@RequestBody UserRequest request) {
        try {
            User user = userService.register(
                    request.getUsername(),
                    request.getPassword(),
                    request.getEmail(),
                    request.getFullName());
            // Don't return password hash
            user.setPasswordHash(null);
            return ResponseEntity.ok(ApiResponse.success("Registration successful", user));
        } catch (FinanceException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(@RequestBody UserRequest request) {
        try {
            User user = userService.login(request.getUsername(), request.getPassword());
            user.setPasswordHash(null);

            Map<String, Object> response = new HashMap<>();
            response.put("user", user);
            response.put("userId", user.getId());

            return ResponseEntity.ok(ApiResponse.success("Login successful", response));
        } catch (FinanceException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<User>> getUser(@PathVariable Long userId) {
        try {
            User user = userService.findById(userId);
            user.setPasswordHash(null);
            return ResponseEntity.ok(ApiResponse.success(user));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
