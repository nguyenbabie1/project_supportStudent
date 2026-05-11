package com.example.projectjavawed.repository;

import com.example.projectjavawed.model.entity.AcademicEvaluation;
import com.example.projectjavawed.model.entity.MentoringSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AcademicEvaluationRepository extends JpaRepository<AcademicEvaluation, Long> {

    Optional<AcademicEvaluation> findBySession(MentoringSession session);
}

