package com.buildsmart.service;

import com.buildsmart.entity.Role;
import com.buildsmart.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RoleService {
    private final RoleRepository roleRepo;

    public List<Role> findAllRoles() {
        return roleRepo.findAll();
    }

    public Optional<Role> findById(Long id) {
        return roleRepo.findById(id);
    }

    public Optional<Role> findByName(String name) {
        return roleRepo.findByName(name);
    }

    public Role createRole(String name, String description) {
        if(roleRepo.existsByName(name)) {
            throw new RuntimeException("Role already exists");
        }
        Role role = new Role();
        role.setName(name);
        role.setDescription(description);
        return roleRepo.save(role);
    }
}
