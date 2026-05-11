package com.example.projectjavawed.repository;

import com.example.projectjavawed.model.entity.User;
import com.example.projectjavawed.model.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    List<User> findByRole(UserRole role);

    @Query("""
            select u from User u
            join u.profile p
            where u.role = :role
              and p.department.id = :departmentId
            order by u.username
            """)
    List<User> findLecturersByDepartment(@Param("role") UserRole role, @Param("departmentId") Long departmentId);
}

