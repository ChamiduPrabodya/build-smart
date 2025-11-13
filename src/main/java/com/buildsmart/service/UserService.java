package com.buildsmart.service;

import com.buildsmart.dto.CreateUserRequest;
import com.buildsmart.entity.Role;
import com.buildsmart.entity.User;
import com.buildsmart.repository.UserRepository;
import com.buildsmart.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final PasswordEncoder passwordEncoder;
    private final ActivityLogService activityLogService;

    public User createUser(CreateUserRequest req, Long adminUserId, String adminName) {
        if(userRepo.existsByUsername(req.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if(userRepo.existsByEmail(req.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        Role role = roleRepo.findById(req.getRoleId())
                .orElseThrow(() -> new RuntimeException("Role not found"));
        
        User u = new User();
        u.setUsername(req.getUsername());
        u.setFullName(req.getFullName());
        u.setEmail(req.getEmail());
        u.setPhone(req.getPhone());
        String rawPassword = req.getPassword();
        String encodedPassword = passwordEncoder.encode(rawPassword);
        System.out.println("=== PASSWORD ENCODING DEBUG ===");
        System.out.println("Raw Password: " + rawPassword);
        System.out.println("Encoded Password: " + encodedPassword);
        System.out.println("Password Length: " + encodedPassword.length());
        System.out.println("Starts with $2a$: " + encodedPassword.startsWith("$2a$"));
        System.out.println("Starts with $2b$: " + encodedPassword.startsWith("$2b$"));
        System.out.println("================================");
        u.setPassword(encodedPassword);
        u.setRole(role);
        u.setActive(req.isActive());
        u.setCreatedAt(LocalDateTime.now());
        u.setUpdatedAt(LocalDateTime.now());
        
        u = userRepo.save(u);
        activityLogService.log(adminUserId, adminName, "CREATE_USER", "Created user: " + u.getUsername());
        return u;
    }

    public User updateUser(Long id, CreateUserRequest req, Long adminUserId, String adminName) {
        User u = userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Check if username/email already exists for other users
        if(!u.getUsername().equals(req.getUsername()) && userRepo.existsByUsername(req.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if(!u.getEmail().equals(req.getEmail()) && userRepo.existsByEmail(req.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        Role role = roleRepo.findById(req.getRoleId())
                .orElseThrow(() -> new RuntimeException("Role not found"));
        
        u.setUsername(req.getUsername());
        u.setFullName(req.getFullName());
        u.setEmail(req.getEmail());
        u.setPhone(req.getPhone());
        u.setRole(role);
        u.setActive(req.isActive());
        u.setUpdatedAt(LocalDateTime.now());
        
        // Only update password if provided
        if(req.getPassword() != null && !req.getPassword().trim().isEmpty()) {
            String rawPassword = req.getPassword();
            String encodedPassword = passwordEncoder.encode(rawPassword);
            System.out.println("=== PASSWORD UPDATE DEBUG ===");
            System.out.println("Raw Password: " + rawPassword);
            System.out.println("Encoded Password: " + encodedPassword);
            System.out.println("Password Length: " + encodedPassword.length());
            System.out.println("Starts with $2a$: " + encodedPassword.startsWith("$2a$"));
            System.out.println("Starts with $2b$: " + encodedPassword.startsWith("$2b$"));
            System.out.println("==============================");
            u.setPassword(encodedPassword);
        }
        
        u = userRepo.save(u);
        activityLogService.log(adminUserId, adminName, "UPDATE_USER", "Updated user: " + u.getUsername());
        return u;
    }

    public void deleteUser(Long id, Long adminUserId, String adminName) {
        User u = userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        userRepo.delete(u);
        activityLogService.log(adminUserId, adminName, "DELETE_USER", "Deleted user: " + u.getUsername());
    }

    public List<User> findAllUsers() {
        return userRepo.findAll();
    }

    public Optional<User> findById(Long id) {
        return userRepo.findById(id);
    }

    public Optional<User> findByUsername(String username) {
        return userRepo.findByUsername(username);
    }

    public Optional<User> findByEmail(String email) {
        return userRepo.findByEmail(email);
    }

    public User updateUser(User user) {
        user.setUpdatedAt(LocalDateTime.now());
        return userRepo.save(user);
    }

    public String encodePassword(String password) {
        return passwordEncoder.encode(password);
    }

    public boolean verifyPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
}
