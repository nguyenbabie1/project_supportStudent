package com.example.projectjavawed.repository;

import com.example.projectjavawed.model.entity.BorrowingDetail;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BorrowingDetailRepository extends JpaRepository<BorrowingDetail, Long> {
}

