package com.buildsmart.config;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class CustomPasswordEncoder implements PasswordEncoder {
    
    private final BCryptPasswordEncoder bcryptEncoder = new BCryptPasswordEncoder();
    
    @Override
    public String encode(CharSequence rawPassword) {
        return bcryptEncoder.encode(rawPassword);
    }
    
    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        // If the stored password is plain text (not BCrypt), compare directly
        if (!encodedPassword.startsWith("$2a$") && !encodedPassword.startsWith("$2b$")) {
            return rawPassword.toString().equals(encodedPassword);
        }
        
        // If the stored password is BCrypt encoded, use BCrypt matcher
        return bcryptEncoder.matches(rawPassword, encodedPassword);
    }
}
