package com.example.projectjavawed.controller;

import com.example.projectjavawed.model.entity.MentoringSession;
import com.example.projectjavawed.repository.MentoringSessionRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/admin/sessions")
@PreAuthorize("hasRole('ADMIN')")
public class AdminSessionsController {

    private final MentoringSessionRepository mentoringSessionRepository;

    public AdminSessionsController(MentoringSessionRepository mentoringSessionRepository) {
        this.mentoringSessionRepository = mentoringSessionRepository;
    }

    @GetMapping
    public String listAll(Model model) {
        List<MentoringSession> sessions = mentoringSessionRepository.findAll();
        sessions.sort(Comparator.comparing(MentoringSession::getSessionTime).reversed());
        model.addAttribute("sessions", sessions);
        return "admin/sessions/list";
    }
}
