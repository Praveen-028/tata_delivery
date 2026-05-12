package com.tata.delivery.controller;

import com.tata.delivery.entity.User;
import com.tata.delivery.security.JwtUtil;
import com.tata.delivery.service.UserService;
import com.tata.delivery.service.EmailService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Authentication controller for login, registration, and password operations
 */
@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserService userService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * User registration endpoint
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> registerUser(@Valid @RequestBody User user) {
        try {
            User registeredUser = userService.registerUser(user);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Registration successful. Your User ID has been sent to your email.");
            response.put("userId", registeredUser.getUserId());
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * User login endpoint
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginRequest) {
        String userId = loginRequest.get("userId");
        String password = loginRequest.get("password");

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(userId, password)
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            // Generate JWT token
            String jwtToken = jwtUtil.generateToken(userDetails);
            String refreshToken = jwtUtil.generateRefreshToken(userDetails);

            // Get user details
            Optional<User> userOpt = userService.findByUserId(userId);
            User user = userOpt.orElseThrow(() -> new RuntimeException("User not found"));

            Map<String, Object> response = new HashMap<>();
            response.put("token", jwtToken);
            response.put("refreshToken", refreshToken);
            response.put("type", "Bearer");
            response.put("userId", user.getUserId());
            response.put("name", user.getName());
            response.put("email", user.getEmail());
            response.put("role", user.getRole().name());
            response.put("expiresIn", jwtUtil.getExpirationTime(jwtToken));

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Invalid credentials");
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Refresh token endpoint
     */
    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refreshToken(@RequestBody Map<String, String> refreshRequest) {
        String refreshToken = refreshRequest.get("refreshToken");

        try {
            if (jwtUtil.isRefreshToken(refreshToken)) {
                String username = jwtUtil.extractUsername(refreshToken);
                UserDetails userDetails = userService.loadUserByUsername(username);

                if (jwtUtil.validateToken(refreshToken, userDetails)) {
                    String newToken = jwtUtil.generateToken(userDetails);
                    String newRefreshToken = jwtUtil.generateRefreshToken(userDetails);

                    Map<String, Object> response = new HashMap<>();
                    response.put("token", newToken);
                    response.put("refreshToken", newRefreshToken);
                    response.put("type", "Bearer");
                    response.put("expiresIn", jwtUtil.getExpirationTime(newToken));

                    return ResponseEntity.ok(response);
                }
            }
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Invalid refresh token");
            return ResponseEntity.badRequest().body(error);
        }

        Map<String, Object> error = new HashMap<>();
        error.put("error", "Invalid refresh token");
        return ResponseEntity.badRequest().body(error);
    }

    /**
     * Forgot password endpoint
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(@RequestBody Map<String, String> request) {
        String userId = request.get("userId");
        String email = request.get("email");

        try {
            Optional<User> userOpt = userService.findByUserId(userId);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                if (user.getEmail().equals(email)) {
                    // Generate reset token (simplified - in production, use proper token generation)
                    String resetToken = "RESET-" + System.currentTimeMillis();
                    
                    // Send reset email
                    emailService.sendPasswordResetEmail(user, resetToken);
                    
                    Map<String, String> response = new HashMap<>();
                    response.put("message", "Password reset link has been sent to your email");
                    return ResponseEntity.ok(response);
                }
            }
            
            Map<String, String> error = new HashMap<>();
            error.put("error", "Invalid user ID or email");
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to process password reset request");
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Reset password endpoint
     */
    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@RequestBody Map<String, String> request) {
        String userId = request.get("userId");
        String newPassword = request.get("newPassword");
        String resetToken = request.get("resetToken");

        try {
            // Validate reset token (simplified validation)
            if (resetToken != null && resetToken.startsWith("RESET-")) {
                userService.resetPassword(userId, newPassword);
                
                Map<String, String> response = new HashMap<>();
                response.put("message", "Password reset successful");
                return ResponseEntity.ok(response);
            }
            
            Map<String, String> error = new HashMap<>();
            error.put("error", "Invalid or expired reset token");
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to reset password");
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Change password endpoint (authenticated user)
     */
    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(@RequestBody Map<String, String> request) {
        String oldPassword = request.get("oldPassword");
        String newPassword = request.get("newPassword");

        try {
            // Get current user from security context
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userId = authentication.getName();

            userService.changePassword(userId, oldPassword, newPassword);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Password changed successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Validate token endpoint
     */
    @GetMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateToken(@RequestHeader("Authorization") String token) {
        try {
            if (token != null && token.startsWith("Bearer ")) {
                String jwtToken = token.substring(7);
                String username = jwtUtil.extractUsername(jwtToken);
                
                Map<String, Object> response = new HashMap<>();
                response.put("valid", true);
                response.put("username", username);
                response.put("expiresIn", jwtUtil.getExpirationTime(jwtToken));
                
                return ResponseEntity.ok(response);
            }
        } catch (Exception e) {
            // Token is invalid
        }

        Map<String, Object> response = new HashMap<>();
        response.put("valid", false);
        return ResponseEntity.ok(response);
    }
}
