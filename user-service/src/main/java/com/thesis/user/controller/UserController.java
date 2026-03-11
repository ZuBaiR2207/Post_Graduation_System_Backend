package com.thesis.user.controller;

import com.thesis.user.dto.UserDTOs.*;
import com.thesis.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService service;

    @GetMapping("/health")
    public ResponseEntity<Map<String,String>> health() {
        return ResponseEntity.ok(Map.of("status","UP","service","user-service"));
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.ok(service.register(req));
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(
            @Valid @RequestBody LoginRequest req, HttpServletRequest httpReq) {
        UserResponse res = service.login(req);
        httpReq.getSession(true);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String,String>> logout(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) session.invalidate();
        return ResponseEntity.ok(Map.of("message","Logged out successfully"));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(@AuthenticationPrincipal UserDetails ud) {
        return ResponseEntity.ok(service.getByEmail(ud.getUsername()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/role/{role}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    public ResponseEntity<List<UserResponse>> getByRole(@PathVariable String role) {
        return ResponseEntity.ok(service.getByRole(role));
    }

    @GetMapping("/supervisor/{supervisorId}/students")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    public ResponseEntity<List<UserResponse>> getStudents(@PathVariable Long supervisorId) {
        return ResponseEntity.ok(service.getStudentsBySupervisor(supervisorId));
    }

    @PutMapping("/{id}/profile")
    public ResponseEntity<UserResponse> updateProfile(
            @PathVariable Long id, @RequestBody UpdateProfileRequest req) {
        return ResponseEntity.ok(service.updateProfile(id, req));
    }

    @PutMapping("/change-password")
    public ResponseEntity<Map<String,String>> changePassword(
            @AuthenticationPrincipal UserDetails ud,
            @Valid @RequestBody ChangePasswordRequest req) {
        service.changePassword(ud.getUsername(), req);
        return ResponseEntity.ok(Map.of("message","Password changed"));
    }

    @PostMapping("/assign-supervisor")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> assignSupervisor(
            @Valid @RequestBody AssignSupervisorRequest req) {
        return ResponseEntity.ok(service.assignSupervisor(req));
    }

    @DeleteMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String,String>> deactivate(@PathVariable Long id) {
        service.deactivateUser(id);
        return ResponseEntity.ok(Map.of("message","User deactivated"));
    }
}
