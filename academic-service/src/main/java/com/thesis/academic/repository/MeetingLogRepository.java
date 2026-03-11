package com.thesis.academic.repository;

import com.thesis.academic.model.MeetingLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MeetingLogRepository extends JpaRepository<MeetingLog, Long> {
    List<MeetingLog> findByThesisId(Long thesisId);
    List<MeetingLog> findByStudentId(Long studentId);
    List<MeetingLog> findBySupervisorId(Long supervisorId);
}
