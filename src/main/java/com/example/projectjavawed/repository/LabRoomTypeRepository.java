package com.example.projectjavawed.repository;

import com.example.projectjavawed.model.entity.LabRoomType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LabRoomTypeRepository extends JpaRepository<LabRoomType, Long> {
    Optional<LabRoomType> findByName(String name);
}

