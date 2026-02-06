package com.office.management.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.office.management.entity.EmployeeStatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class EmployeeDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        @Size(max = 20, message = "Employee code must not exceed 20 characters")
        private String employeeCode;

        @NotBlank(message = "First name is required")
        @Size(max = 50, message = "First name must not exceed 50 characters")
        private String firstName;

        @NotBlank(message = "Last name is required")
        @Size(max = 50, message = "Last name must not exceed 50 characters")
        private String lastName;

        @NotBlank(message = "Email is required")
        @Email(message = "Email should be valid")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        private String email;

        @Pattern(regexp = "^[0-9]{10,15}$", message = "Phone number must be 10-15 digits")
        private String phoneNumber;

        @Past(message = "Date of birth must be in the past")
        private LocalDate dateOfBirth;

        @PastOrPresent(message = "Date of joining cannot be in the future")
        private LocalDate dateOfJoining;

        @Size(max = 50, message = "Department must not exceed 50 characters")
        private String department;

        @Size(max = 50, message = "Designation must not exceed 50 characters")
        private String designation;

        private UUID reportingManagerId;

        private EmployeeStatus status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Update {
        @Size(max = 50, message = "First name must not exceed 50 characters")
        private String firstName;

        @Size(max = 50, message = "Last name must not exceed 50 characters")
        private String lastName;

        @Email(message = "Email should be valid")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        private String email;

        @Pattern(regexp = "^[0-9]{10,15}$", message = "Phone number must be 10-15 digits")
        private String phoneNumber;

        @Past(message = "Date of birth must be in the past")
        private LocalDate dateOfBirth;

        @Size(max = 50, message = "Department must not exceed 50 characters")
        private String department;

        @Size(max = 50, message = "Designation must not exceed 50 characters")
        private String designation;

        private UUID reportingManagerId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Response {
        private UUID employeeId;
        private String employeeCode;
        private String firstName;
        private String lastName;
        private String fullName;
        private String email;
        private String phoneNumber;
        private LocalDate dateOfBirth;
        private LocalDate dateOfJoining;
        private String department;
        private String designation;
        private ManagerInfo reportingManager;
        private EmployeeStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ManagerInfo {
        private UUID employeeId;
        private String employeeCode;
        private String fullName;
        private String email;
        private String designation;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusUpdate {
        @NotNull(message = "Status is required")
        private EmployeeStatus status;
    }
}
