package com.example.projectjavawed.service;

import com.example.projectjavawed.model.entity.Lecturer;
import com.example.projectjavawed.model.entity.User;
import com.example.projectjavawed.model.entity.UserProfile;
import com.example.projectjavawed.model.enums.UserRole;
import com.example.projectjavawed.repository.UserRepository;
import com.example.projectjavawed.web.dto.RegisterRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void register(RegisterRequest req) {
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new IllegalArgumentException("Mật khẩu nhập lại không khớp");
        }
        if (userRepository.findByUsername(req.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username đã tồn tại");
        }

        UserRole role = parseRole(req.getRole());
        if (role == UserRole.admin) {
            throw new IllegalArgumentException("Không thể tự đăng ký quyền Admin");
        }

        User user = new User();
        user.setUsername(req.getUsername());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole(role);

        UserProfile profile = new UserProfile();
        profile.setUser(user);
        user.setProfile(profile);

        if (role == UserRole.lecturer) {
            Lecturer lecturer = new Lecturer();
            lecturer.setUser(user);
            user.setLecturer(lecturer);
        }

        userRepository.save(user);
    }

    private UserRole parseRole(String raw) {
        if (raw == null) return UserRole.student;
        return switch (raw.trim().toLowerCase()) {
            case "student" -> UserRole.student;
            case "lecturer" -> UserRole.lecturer;
            case "admin" -> UserRole.admin;
            default -> throw new IllegalArgumentException("Role không hợp lệ");
        };
    }
}

