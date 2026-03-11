package com.thesis.user.service;

import com.thesis.user.dto.UserDTOs.*;
import com.thesis.user.model.User;
import com.thesis.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;

    public UserResponse register(RegisterRequest req) {
        if (repo.existsByEmail(req.getEmail()))
            throw new RuntimeException("Email already in use");
        User user = User.builder()
                .email(req.getEmail())
                .password(encoder.encode(req.getPassword()))
                .fullName(req.getFullName())
                .phone(req.getPhone())
                .department(req.getDepartment())
                .role(req.getRole())
                .supervisorId(req.getSupervisorId())
                .active(true)
                .build();
        return toResponse(repo.save(user));
    }

    public UserResponse login(LoginRequest req) {
        var auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(auth);
        return toResponse(repo.findByEmail(req.getEmail()).orElseThrow());
    }

    public UserResponse getByEmail(String email) {
        return toResponse(repo.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found")));
    }

    public UserResponse getById(Long id) {
        return toResponse(repo.findById(id).orElseThrow(() -> new RuntimeException("User not found")));
    }

    public List<UserResponse> getAll() {
        return repo.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<UserResponse> getByRole(String role) {
        return repo.findByRole(User.Role.valueOf(role))
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<UserResponse> getStudentsBySupervisor(Long supervisorId) {
        return repo.findBySupervisorId(supervisorId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public UserResponse updateProfile(Long id, UpdateProfileRequest req) {
        User user = repo.findById(id).orElseThrow();
        if (req.getFullName()   != null) user.setFullName(req.getFullName());
        if (req.getPhone()      != null) user.setPhone(req.getPhone());
        if (req.getDepartment() != null) user.setDepartment(req.getDepartment());
        return toResponse(repo.save(user));
    }

    public void changePassword(String email, ChangePasswordRequest req) {
        User user = repo.findByEmail(email).orElseThrow();
        if (!encoder.matches(req.getCurrentPassword(), user.getPassword()))
            throw new RuntimeException("Current password is incorrect");
        user.setPassword(encoder.encode(req.getNewPassword()));
        repo.save(user);
    }

    public UserResponse assignSupervisor(AssignSupervisorRequest req) {
        User student = repo.findById(req.getStudentId()).orElseThrow();
        if (student.getRole() != User.Role.STUDENT)
            throw new RuntimeException("Target user is not a student");
        // verify supervisor exists
        repo.findById(req.getSupervisorId())
                .orElseThrow(() -> new RuntimeException("Supervisor not found"));
        student.setSupervisorId(req.getSupervisorId());
        return toResponse(repo.save(student));
    }

    public void deactivateUser(Long id) {
        User user = repo.findById(id).orElseThrow();
        user.setActive(false);
        repo.save(user);
    }

    private UserResponse toResponse(User u) {
        return UserResponse.builder()
                .id(u.getId())
                .email(u.getEmail())
                .fullName(u.getFullName())
                .phone(u.getPhone())
                .department(u.getDepartment())
                .role(u.getRole().name())
                .supervisorId(u.getSupervisorId())
                .active(u.isActive())
                .createdAt(u.getCreatedAt() != null ? u.getCreatedAt().toString() : null)
                .build();
    }
}
