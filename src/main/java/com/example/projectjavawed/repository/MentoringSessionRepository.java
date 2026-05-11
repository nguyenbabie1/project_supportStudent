package com.example.projectjavawed.repository;

import com.example.projectjavawed.model.entity.MentoringSession;
import com.example.projectjavawed.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MentoringSessionRepository extends JpaRepository<MentoringSession, Long> {

    List<MentoringSession> findByStudent(User student);

    List<MentoringSession> findByLecturer(User lecturer);

    boolean existsByLecturerAndSessionTime(User lecturer, LocalDateTime sessionTime);

    Optional<MentoringSession> findByLecturerAndSessionTime(User lecturer, LocalDateTime sessionTime);
}

