package com.thesis.academic.service;

import com.thesis.academic.model.*;
import com.thesis.academic.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AcademicService {

    private final ThesisRepository       thesisRepo;
    private final MeetingLogRepository   meetingRepo;
    private final EvaluationFormRepository evalRepo;

    // ── Thesis ──────────────────────────────────────────────────────────────

    public Thesis createThesis(Thesis thesis) {
        thesis.setStatus(Thesis.Status.DRAFT);
        thesis.setCompletionPercentage(0);
        return thesisRepo.save(thesis);
    }

    public Thesis submitThesis(Long id, Long studentId) {
        Thesis t = getThesisById(id);
        if (!t.getStudentId().equals(studentId)) throw new RuntimeException("Access denied");
        if (t.getStatus() != Thesis.Status.DRAFT && t.getStatus() != Thesis.Status.REVISION)
            throw new RuntimeException("Cannot submit in current status");
        t.setStatus(Thesis.Status.SUBMITTED);
        return thesisRepo.save(t);
    }

    public Thesis updateStatus(Long id, Thesis.Status status) {
        Thesis t = getThesisById(id);
        t.setStatus(status);
        return thesisRepo.save(t);
    }

    public Thesis updateProgress(Long id, int percentage) {
        if (percentage < 0 || percentage > 100) throw new RuntimeException("Percentage must be 0-100");
        Thesis t = getThesisById(id);
        t.setCompletionPercentage(percentage);
        if (percentage == 100) t.setStatus(Thesis.Status.COMPLETED);
        return thesisRepo.save(t);
    }

    public Thesis getThesisById(Long id) {
        return thesisRepo.findById(id).orElseThrow(() -> new RuntimeException("Thesis not found"));
    }

    public List<Thesis> getByStudent(Long studentId)     { return thesisRepo.findByStudentId(studentId); }
    public List<Thesis> getBySupervisor(Long supId)      { return thesisRepo.findBySupervisorId(supId); }
    public List<Thesis> getAll()                         { return thesisRepo.findAll(); }
    public List<Thesis> getLagging()                     { return thesisRepo.findLaggingTheses(); }

    // ── Meeting Logs ─────────────────────────────────────────────────────────

    public MeetingLog logMeeting(MeetingLog log) { return meetingRepo.save(log); }

    public MeetingLog updateMeeting(Long id, MeetingLog updated) {
        MeetingLog log = meetingRepo.findById(id).orElseThrow(() -> new RuntimeException("Meeting not found"));
        if (updated.getAgenda()      != null) log.setAgenda(updated.getAgenda());
        if (updated.getNotes()       != null) log.setNotes(updated.getNotes());
        if (updated.getActionItems() != null) log.setActionItems(updated.getActionItems());
        return meetingRepo.save(log);
    }

    public void deleteMeeting(Long id) { meetingRepo.deleteById(id); }

    public List<MeetingLog> getMeetingsByThesis(Long thesisId)   { return meetingRepo.findByThesisId(thesisId); }
    public List<MeetingLog> getMeetingsByStudent(Long studentId) { return meetingRepo.findByStudentId(studentId); }

    // ── Evaluation Forms ──────────────────────────────────────────────────────

    public EvaluationForm submitEvaluation(EvaluationForm form) {
        double avg = (form.getResearchQuality() + form.getWritingQuality() +
                      form.getMethodology() + form.getOriginality() +
                      form.getPresentation()) / 5.0;
        form.setOverallScore(avg);
        return evalRepo.save(form);
    }

    public List<EvaluationForm> getEvalsByThesis(Long thesisId)     { return evalRepo.findByThesisId(thesisId); }
    public List<EvaluationForm> getEvalsByStudent(Long studentId)   { return evalRepo.findByStudentId(studentId); }
    public List<EvaluationForm> getEvalsByEvaluator(Long evalId)    { return evalRepo.findByEvaluatorId(evalId); }
}
