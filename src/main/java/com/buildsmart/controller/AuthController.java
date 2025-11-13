package com.buildsmart.controller;

import com.buildsmart.entity.User;
import com.buildsmart.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@Controller
public class AuthController {
    
    @Autowired
    private UserService userService;


    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login.html";
        }
        
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        String role = user.getRole().getName();
        
        // Redirect based on role
        switch (role) {
            case "ROLE_IT":
                return "redirect:/user-management.html";
            case "ROLE_ADMIN":
                return "redirect:/admin.html";
            case "ROLE_FINANCE":
                return "redirect:/finance.html";
            case "ROLE_PM":
                return "redirect:/projects.html";
            case "ROLE_HR":
                return "redirect:/employees.html";
            case "ROLE_SITE":
                return "redirect:/site-manager.html";
            default:
                return "redirect:/login.html?error=true";
        }
    }

    @GetMapping("/logout")
    public String logout() {
        SecurityContextHolder.clearContext();
        return "redirect:/login.html?logout=true";
    }

    @GetMapping("/api/user/profile")
    @ResponseBody
    public User getCurrentUserProfile(Authentication authentication) {
        System.out.println("Profile API called - Authentication: " + authentication);
        
        if (authentication == null || !authentication.isAuthenticated()) {
            System.out.println("User not authenticated");
            throw new RuntimeException("User not authenticated");
        }
        
        System.out.println("Authenticated user: " + authentication.getName());
        
        User user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        System.out.println("Found user: " + user.getUsername() + " (" + user.getFullName() + ")");
        return user;
    }

    @PutMapping("/api/user/profile/email")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateEmail(@RequestBody Map<String, String> request, 
                                                          Authentication authentication) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body(Map.of("success", false, "message", "User not authenticated"));
            }

            String newEmail = request.get("email");
            if (newEmail == null || newEmail.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Email is required"));
            }

            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Check if email is already taken by another user
            if (userService.findByEmail(newEmail).isPresent() && !user.getEmail().equals(newEmail)) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Email is already taken"));
            }

            user.setEmail(newEmail);
            userService.updateUser(user);

            return ResponseEntity.ok(Map.of("success", true, "message", "Email updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Failed to update email: " + e.getMessage()));
        }
    }

    @PutMapping("/api/user/profile/password")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updatePassword(@RequestBody Map<String, String> request, 
                                                            Authentication authentication) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body(Map.of("success", false, "message", "User not authenticated"));
            }

            String currentPassword = request.get("currentPassword");
            String newPassword = request.get("newPassword");
            String confirmPassword = request.get("confirmPassword");

            if (currentPassword == null || newPassword == null || confirmPassword == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "All password fields are required"));
            }

            if (!newPassword.equals(confirmPassword)) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "New passwords do not match"));
            }

            if (newPassword.length() < 6) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "New password must be at least 6 characters long"));
            }

            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Verify current password
            if (!userService.verifyPassword(currentPassword, user.getPassword())) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Current password is incorrect"));
            }

            // Update password
            user.setPassword(userService.encodePassword(newPassword));
            userService.updateUser(user);

            return ResponseEntity.ok(Map.of("success", true, "message", "Password updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Failed to update password: " + e.getMessage()));
        }
    }

    @PutMapping("/api/user/profile/phone")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updatePhone(@RequestBody Map<String, String> request, 
                                                          Authentication authentication) {
        try {
            if (authentication == null || !authentication.isAuthenticated()) {
                return ResponseEntity.status(401).body(Map.of("success", false, "message", "User not authenticated"));
            }

            String newPhone = request.get("phone");
            if (newPhone == null || newPhone.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Phone number is required"));
            }

            User user = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            user.setPhone(newPhone);
            userService.updateUser(user);

            return ResponseEntity.ok(Map.of("success", true, "message", "Phone number updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Failed to update phone number: " + e.getMessage()));
        }
    }
}
