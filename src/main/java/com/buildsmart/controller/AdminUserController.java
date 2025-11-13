package com.buildsmart.controller;

import com.buildsmart.dto.CreateUserRequest;
import com.buildsmart.dto.UserDto;
import com.buildsmart.entity.User;
import com.buildsmart.service.UserService;
import com.buildsmart.service.RoleService;
import com.buildsmart.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminUserController {
    private final UserService userService;
    private final RoleService roleService;
    private final UserRepository userRepo;

    @GetMapping
    public List<UserDto> allUsers() {
        return userService.findAllUsers().stream()
                .map(UserDto::from)
                .collect(Collectors.toList());
    }

    @PostMapping
    public ResponseEntity<UserDto> create(@Valid @RequestBody CreateUserRequest req, Principal principal) {
        User admin = userRepo.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("Admin not found"));
        User u = userService.createUser(req, admin.getId(), admin.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(UserDto.from(u));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDto> update(@PathVariable Long id, @Valid @RequestBody CreateUserRequest req, Principal principal) {
        User admin = userRepo.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("Admin not found"));
        User u = userService.updateUser(id, req, admin.getId(), admin.getUsername());
        return ResponseEntity.ok(UserDto.from(u));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Principal principal) {
        User admin = userRepo.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("Admin not found"));
        userService.deleteUser(id, admin.getId(), admin.getUsername());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUser(@PathVariable Long id) {
        User user = userService.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(UserDto.from(user));
    }

    @GetMapping("/roles")
    public ResponseEntity<List<com.buildsmart.entity.Role>> getAllRoles() {
        return ResponseEntity.ok(roleService.findAllRoles());
    }
}
