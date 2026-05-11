package com.example.projectjavawed.model.entity;

import com.example.projectjavawed.model.enums.MentoringSessionStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "mentoring_sessions",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_lecturer_session_time", columnNames = {"lecturer_id", "session_time"}),
                @UniqueConstraint(name = "uk_student_session_time", columnNames = {"student_id", "session_time"})
        },
        indexes = {
                @Index(name = "idx_session_time", columnList = "session_time"),
                @Index(name = "idx_student", columnList = "student_id"),
                @Index(name = "idx_lecturer", columnList = "lecturer_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class MentoringSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne
    @JoinColumn(name = "lecturer_id", nullable = false)
    private User lecturer;

    @Column(name = "session_time", nullable = false)
    private LocalDateTime sessionTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private MentoringSessionStatus status = MentoringSessionStatus.pending;

    @OneToOne(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    private AcademicEvaluation evaluation;

    @OneToOne(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    private BorrowingRecord borrowingRecord;
}

