package com.example.projectjavawed.repository;

import com.example.projectjavawed.model.entity.BorrowingRecord;
import com.example.projectjavawed.model.entity.MentoringSession;
import com.example.projectjavawed.model.entity.User;
import com.example.projectjavawed.model.enums.BorrowingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BorrowingRecordRepository extends JpaRepository<BorrowingRecord, Long> {

    Optional<BorrowingRecord> findBySession(MentoringSession session);

    List<BorrowingRecord> findByStudent(User student);

    List<BorrowingRecord> findByStatusOrderByCreatedAtDesc(BorrowingStatus status);
}

