package com.example.projectjavawed.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "academic_evaluations")
@Getter
@Setter
@NoArgsConstructor
public class AcademicEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "session_id", unique = true, nullable = false)
    private MentoringSession session;

    @ManyToOne
    @JoinColumn(name = "lecturer_id", nullable = false)
    private User lecturer;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Lob
    @Column(name = "evaluation")
    private String evaluation;

    /** Nhận xét buổi tư vấn (tách khỏi đánh giá năng lực). */
    @Lob
    @Column(name = "lecturer_comment")
    private String lecturerComment;

    /** Điểm đánh giá năng lực (1–5). */
    @Column(name = "rating")
    private Integer rating;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}

