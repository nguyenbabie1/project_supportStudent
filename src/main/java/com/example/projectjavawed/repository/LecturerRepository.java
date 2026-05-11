package com.example.projectjavawed.repository;

import com.example.projectjavawed.model.entity.Lecturer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LecturerRepository extends JpaRepository<Lecturer, Long> {
}

