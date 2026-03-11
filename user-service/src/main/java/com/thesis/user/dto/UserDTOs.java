package com.thesis.user.dto;

import com.thesis.user.model.User;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

public class UserDTOs {

    @Data
    public static class RegisterRequest {
        @Email @NotBlank private String email;
        @NotBlank @Size(min = 6) private String password;
        @NotBlank private String fullName;
        @NotBlank private String phone;
        @NotBlank private String department;
        private User.Role role = User.Role.STUDENT;
        private Long supervisorId;
    }

    @Data
    public static class LoginRequest {
        @Email @NotBlank private String email;
        @NotBlank private String password;
    }

    @Data
    public static class UpdateProfileRequest {
        private String fullName;
        private String phone;
        private String department;
    }

    @Data
    public static class ChangePasswordRequest {
        @NotBlank private String currentPassword;
        @NotBlank @Size(min = 6) private String newPassword;
    }

    @Data
    public static class AssignSupervisorRequest {
        @NotNull private Long studentId;
        @NotNull private Long supervisorId;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class UserResponse {
        private Long id;
        private String email;
        private String fullName;
        private String phone;
        private String department;
        private String role;
        private Long supervisorId;
        private boolean active;
        private String createdAt;
    }
}
