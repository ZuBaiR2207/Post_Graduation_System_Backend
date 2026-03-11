package com.thesis.academic.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "evaluation_forms")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class EvaluationForm {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) private Long thesisId;
    @Column(nullable = false) private Long evaluatorId;   // supervisor or examiner
    @Column(nullable = false) private Long studentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EvaluationType type;

    // Scoring criteria (1-10 each)
    private int researchQuality;
    private int writingQuality;
    private int methodology;
    private int originality;
    private int presentation;

    private double overallScore;  // computed average

    @Column(columnDefinition = "TEXT") private String comments;
    @Column(columnDefinition = "TEXT") private String recommendations;

    @Enumerated(EnumType.STRING)
    private Grade grade;

    private LocalDateTime evaluatedAt;
    @PrePersist protected void onCreate() {
        evaluatedAt = LocalDateTime.now();
        overallScore = (researchQuality + writingQuality +
                        methodology + originality + presentation) / 5.0;
    }

    public enum EvaluationType { PROPOSAL, MID_TERM, FINAL_VIVA }
    public enum Grade          { A, B, C, D, F, PASS, FAIL }
}
