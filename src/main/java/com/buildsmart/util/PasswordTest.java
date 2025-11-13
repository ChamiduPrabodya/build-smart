package com.buildsmart.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.buildsmart.config.CustomPasswordEncoder;

public class PasswordTest {
    public static void main(String[] args) {
        CustomPasswordEncoder encoder = new CustomPasswordEncoder();
        
        String testPassword = "testpass123";
        String encodedPassword = encoder.encode(testPassword);
        
        System.out.println("Original Password: " + testPassword);
        System.out.println("Encoded Password: " + encodedPassword);
        System.out.println("Password Length: " + encodedPassword.length());
        System.out.println("Starts with $2a$: " + encodedPassword.startsWith("$2a$"));
        System.out.println("Starts with $2b$: " + encodedPassword.startsWith("$2b$"));
        
        // Test matching
        boolean matches = encoder.matches(testPassword, encodedPassword);
        System.out.println("Password matches: " + matches);
        
        // Test with plain text password (like in database)
        String plainTextPassword = "123it";
        boolean matchesPlain = encoder.matches(plainTextPassword, plainTextPassword);
        System.out.println("Plain text password matches: " + matchesPlain);
    }
}
