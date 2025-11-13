package com.buildsmart.dto;

import com.buildsmart.entity.User;
import lombok.Data;
import lombok.Builder;
import java.time.LocalDateTime;

@Data
@Builder
public class UserDto {
    private Long id;
    private String username;
    private String fullName;
    private String email;
    private String phone;
    private boolean active;
    private String roleName;
    private Long roleId; // Added for form handling
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public static UserDto from(User user) {
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .active(user.isActive())
                .roleName(user.getRole() != null ? user.getRole().getName() : null)
                .roleId(user.getRole() != null ? user.getRole().getId() : null)
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
