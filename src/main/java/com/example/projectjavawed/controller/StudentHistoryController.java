package com.example.projectjavawed.controller;

import com.example.projectjavawed.model.entity.MentoringSession;
import com.example.projectjavawed.model.entity.User;
import com.example.projectjavawed.model.enums.MentoringSessionStatus;
import com.example.projectjavawed.repository.MentoringSessionRepository;
import com.example.projectjavawed.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Comparator;

@Controller
@RequestMapping("/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentHistoryController {

    private final UserRepository userRepository;
    private final MentoringSessionRepository mentoringSessionRepository;

    public StudentHistoryController(UserRepository userRepository, MentoringSessionRepository mentoringSessionRepository) {
        this.userRepository = userRepository;
        this.mentoringSessionRepository = mentoringSessionRepository;
    }

    @GetMapping("/history")
    public String history(Authentication authentication, Model model) {
        User student = userRepository.findByUsername(authentication.getName()).orElseThrow();
        var sessions = mentoringSessionRepository.findByStudent(student);
        sessions.sort(Comparator.comparing(MentoringSession::getSessionTime).reversed());
        model.addAttribute("sessions", sessions);
        model.addAttribute("studentDisplayName", displayName(student));
        model.addAttribute("studentUsername", student.getUsername());
        model.addAttribute("historyTotal", sessions.size());
        model.addAttribute("historyPending",
                sessions.stream().filter(s -> s.getStatus() == MentoringSessionStatus.pending).count());
        model.addAttribute("historyConfirmed",
                sessions.stream().filter(s -> s.getStatus() == MentoringSessionStatus.confirmed).count());
        model.addAttribute("historyCompleted",
                sessions.stream().filter(s -> s.getStatus() == MentoringSessionStatus.completed).count());
        return "student/history";
    }

    private String displayName(User user) {
        if (user.getProfile() != null && user.getProfile().getFullName() != null
                && !user.getProfile().getFullName().isBlank()) {
            return user.getProfile().getFullName();
        }
        return user.getUsername();
    }
}

