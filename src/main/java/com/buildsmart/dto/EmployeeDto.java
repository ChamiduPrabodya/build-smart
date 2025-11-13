package com.buildsmart.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeDto {
    private Long id;

    @NotBlank(message = "Full name is required")
    private String fullName;

    private String employeeId;

    @NotBlank(message = "NIC number is required")
    private String nicNumber;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be exactly 10 digits")
    private String phoneNumber;

    @Email(message = "Email must be a valid email address")
    private String email;

    @NotBlank(message = "Address is required")
    private String address;

    @NotNull(message = "Hire date is required")
    private LocalDate hireDate;

    @NotBlank(message = "Job role is required")
    private String jobRole;

    @NotBlank(message = "Department is required")
    private String department;

    @NotBlank(message = "Emergency contact is required")
    private String emergencyContact;

    private Double salary;

    private String notes;

    @NotBlank(message = "Status is required")
    private String status;

    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;
}
