package com.buildsmart.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CreateUserRequest {
    @NotBlank(message = "Username is required")
    private String username;
    
    @NotBlank(message = "Full name is required")
    private String fullName;
    
    @Email(message = "Valid email is required")
    @Pattern(regexp = ".*@.*\\.com$", message = "Email must contain @ and end with .com")
    private String email; // Primary email address
    
    @Size(min = 5, message = "Password must be at least 5 characters long")
    private String password; // Optional for updates
    
    private String phone;
    
    @NotNull(message = "Role ID is required")
    private Long roleId;
    
    private boolean active = true; // User status
}
