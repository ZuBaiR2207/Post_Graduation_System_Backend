package com.thesis.academic.repository;

import com.thesis.academic.model.EvaluationForm;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EvaluationFormRepository extends JpaRepository<EvaluationForm, Long> {
    List<EvaluationForm> findByThesisId(Long thesisId);
    List<EvaluationForm> findByStudentId(Long studentId);
    List<EvaluationForm> findByEvaluatorId(Long evaluatorId);
}
