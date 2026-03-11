package com.thesis.academic.controller;

import com.thesis.academic.model.*;
import com.thesis.academic.service.AcademicService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/academic")
@RequiredArgsConstructor
public class AcademicController {

    private final AcademicService service;

    @GetMapping("/health")
    public ResponseEntity<Map<String,String>> health() {
        return ResponseEntity.ok(Map.of("status","UP","service","academic-service"));
    }

    // ── Thesis ──────────────────────────────────────────────────────────────

    @PostMapping("/theses")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Thesis> createThesis(@RequestBody Thesis thesis) {
        return ResponseEntity.ok(service.createThesis(thesis));
    }

    @PostMapping("/theses/{id}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Thesis> submit(@PathVariable Long id, @RequestParam Long studentId) {
        return ResponseEntity.ok(service.submitThesis(id, studentId));
    }

    @PutMapping("/theses/{id}/status")
    @PreAuthorize("hasAnyRole('SUPERVISOR','ADMIN')")
    public ResponseEntity<Thesis> updateStatus(
            @PathVariable Long id, @RequestParam Thesis.Status status) {
        return ResponseEntity.ok(service.updateStatus(id, status));
    }

    @PutMapping("/theses/{id}/progress")
    @PreAuthorize("hasAnyRole('STUDENT','SUPERVISOR')")
    public ResponseEntity<Thesis> updateProgress(
            @PathVariable Long id, @RequestParam int percentage) {
        return ResponseEntity.ok(service.updateProgress(id, percentage));
    }

    @GetMapping("/theses/{id}")
    public ResponseEntity<Thesis> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getThesisById(id));
    }

    @GetMapping("/theses/student/{studentId}")
    public ResponseEntity<List<Thesis>> byStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(service.getByStudent(studentId));
    }

    @GetMapping("/theses/supervisor/{supervisorId}")
    @PreAuthorize("hasAnyRole('SUPERVISOR','ADMIN')")
    public ResponseEntity<List<Thesis>> bySupervisor(@PathVariable Long supervisorId) {
        return ResponseEntity.ok(service.getBySupervisor(supervisorId));
    }

    @GetMapping("/theses")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Thesis>> all() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/theses/lagging")
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    public ResponseEntity<List<Thesis>> lagging() {
        return ResponseEntity.ok(service.getLagging());
    }

    // ── Meeting Logs ─────────────────────────────────────────────────────────

    @PostMapping("/meetings")
    @PreAuthorize("hasAnyRole('SUPERVISOR','STUDENT')")
    public ResponseEntity<MeetingLog> logMeeting(@RequestBody MeetingLog log) {
        return ResponseEntity.ok(service.logMeeting(log));
    }

    @PutMapping("/meetings/{id}")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public ResponseEntity<MeetingLog> updateMeeting(
            @PathVariable Long id, @RequestBody MeetingLog log) {
        return ResponseEntity.ok(service.updateMeeting(id, log));
    }

    @DeleteMapping("/meetings/{id}")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public ResponseEntity<Map<String,String>> deleteMeeting(@PathVariable Long id) {
        service.deleteMeeting(id);
        return ResponseEntity.ok(Map.of("message","Meeting log deleted"));
    }

    @GetMapping("/meetings/thesis/{thesisId}")
    public ResponseEntity<List<MeetingLog>> meetingsByThesis(@PathVariable Long thesisId) {
        return ResponseEntity.ok(service.getMeetingsByThesis(thesisId));
    }

    @GetMapping("/meetings/student/{studentId}")
    public ResponseEntity<List<MeetingLog>> meetingsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(service.getMeetingsByStudent(studentId));
    }

    // ── Evaluation Forms ──────────────────────────────────────────────────────

    @PostMapping("/evaluations")
    @PreAuthorize("hasAnyRole('SUPERVISOR','ADMIN')")
    public ResponseEntity<EvaluationForm> submitEvaluation(@RequestBody EvaluationForm form) {
        return ResponseEntity.ok(service.submitEvaluation(form));
    }

    @GetMapping("/evaluations/thesis/{thesisId}")
    public ResponseEntity<List<EvaluationForm>> evalsByThesis(@PathVariable Long thesisId) {
        return ResponseEntity.ok(service.getEvalsByThesis(thesisId));
    }

    @GetMapping("/evaluations/student/{studentId}")
    public ResponseEntity<List<EvaluationForm>> evalsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(service.getEvalsByStudent(studentId));
    }
}
