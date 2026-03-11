package com.thesis.academic.repository;

import com.thesis.academic.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ThesisRepository extends JpaRepository<Thesis, Long> {
    List<Thesis> findByStudentId(Long studentId);
    List<Thesis> findBySupervisorId(Long supervisorId);
    List<Thesis> findByStatus(Thesis.Status status);

    @Query("SELECT t FROM Thesis t WHERE t.completionPercentage < 50 AND t.status = 'IN_PROGRESS'")
    List<Thesis> findLaggingTheses();
}
