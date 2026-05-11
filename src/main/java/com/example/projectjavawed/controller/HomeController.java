package com.example.projectjavawed.controller;

import com.example.projectjavawed.model.entity.MentoringSession;
import com.example.projectjavawed.model.entity.User;
import com.example.projectjavawed.model.enums.MentoringSessionStatus;
import com.example.projectjavawed.model.enums.UserRole;
import com.example.projectjavawed.repository.MentoringSessionRepository;
import com.example.projectjavawed.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class HomeController {
    private final MentoringSessionRepository mentoringSessionRepository;
    private final UserRepository userRepository;

    public HomeController(MentoringSessionRepository mentoringSessionRepository, UserRepository userRepository) {
        this.mentoringSessionRepository = mentoringSessionRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        if (authentication == null) {
            return "redirect:/auth/login";
        }
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        model.addAttribute("greetingName", displayName(user));
        UserRole role = user.getRole();
        model.addAttribute("userRole", role.name());

        if (role == UserRole.admin) {
            model.addAttribute("dashboardScope", "global");
            loadDashboardGlobal(model);
        } else if (role == UserRole.student) {
            model.addAttribute("dashboardScope", "student");
            List<MentoringSession> sessions = mentoringSessionRepository.findByStudent(user);
            loadDashboardPersonal(model, sessions, true);
        } else {
            model.addAttribute("dashboardScope", "lecturer");
            List<MentoringSession> sessions = mentoringSessionRepository.findByLecturer(user);
            loadDashboardPersonal(model, sessions, false);
        }
        return "dashboard";
    }

    private void loadDashboardGlobal(Model model) {
        List<MentoringSession> sessions = mentoringSessionRepository.findAll();
        long totalSessions = sessions.size();
        long pendingSessions = sessions.stream().filter(s -> s.getStatus() == MentoringSessionStatus.pending).count();
        long completedSessions = sessions.stream().filter(s -> s.getStatus() == MentoringSessionStatus.completed).count();

        long totalLecturers = userRepository.findByRole(UserRole.lecturer).size();
        long totalStudents = userRepository.findByRole(UserRole.student).size();

        Map<User, Long> lecturerStats = sessions.stream()
                .collect(Collectors.groupingBy(MentoringSession::getLecturer, Collectors.counting()));
        Map<User, Long> studentStats = sessions.stream()
                .collect(Collectors.groupingBy(MentoringSession::getStudent, Collectors.counting()));

        List<DashboardRankItem> topLecturers = lecturerStats.entrySet().stream()
                .sorted(Map.Entry.<User, Long>comparingByValue().reversed())
                .limit(5)
                .map(e -> new DashboardRankItem(displayName(e.getKey()), e.getValue()))
                .toList();

        List<DashboardRankItem> topStudents = studentStats.entrySet().stream()
                .sorted(Map.Entry.<User, Long>comparingByValue().reversed())
                .limit(5)
                .map(e -> new DashboardRankItem(displayName(e.getKey()), e.getValue()))
                .toList();

        List<MentoringSession> recentSessions = sessions.stream()
                .sorted(Comparator.comparing(MentoringSession::getSessionTime).reversed())
                .limit(6)
                .toList();

        model.addAttribute("totalSessions", totalSessions);
        model.addAttribute("pendingSessions", pendingSessions);
        model.addAttribute("completedSessions", completedSessions);
        model.addAttribute("cancelledSessions",
                sessions.stream().filter(s -> s.getStatus() == MentoringSessionStatus.cancelled).count());
        model.addAttribute("totalLecturers", totalLecturers);
        model.addAttribute("totalStudents", totalStudents);
        model.addAttribute("topLecturers", topLecturers);
        model.addAttribute("topStudents", topStudents);
        model.addAttribute("recentSessions", recentSessions);
    }

    private void loadDashboardPersonal(Model model, List<MentoringSession> sessions, boolean isStudent) {
        long totalSessions = sessions.size();
        long pendingSessions = sessions.stream().filter(s -> s.getStatus() == MentoringSessionStatus.pending).count();
        long completedSessions = sessions.stream().filter(s -> s.getStatus() == MentoringSessionStatus.completed).count();
        long cancelledSessions = sessions.stream().filter(s -> s.getStatus() == MentoringSessionStatus.cancelled).count();

        model.addAttribute("totalSessions", totalSessions);
        model.addAttribute("pendingSessions", pendingSessions);
        model.addAttribute("completedSessions", completedSessions);
        model.addAttribute("cancelledSessions", cancelledSessions);
        model.addAttribute("totalLecturers", 0L);
        model.addAttribute("totalStudents", 0L);

        if (isStudent) {
            Map<User, Long> lecturerStats = sessions.stream()
                    .filter(s -> s.getLecturer() != null)
                    .collect(Collectors.groupingBy(MentoringSession::getLecturer, Collectors.counting()));
            List<DashboardRankItem> topLecturers = lecturerStats.entrySet().stream()
                    .sorted(Map.Entry.<User, Long>comparingByValue().reversed())
                    .limit(5)
                    .map(e -> new DashboardRankItem(displayName(e.getKey()), e.getValue()))
                    .toList();
            model.addAttribute("topLecturers", topLecturers);
            model.addAttribute("topStudents", List.<DashboardRankItem>of());
        } else {
            Map<User, Long> studentStats = sessions.stream()
                    .filter(s -> s.getStudent() != null)
                    .collect(Collectors.groupingBy(MentoringSession::getStudent, Collectors.counting()));
            List<DashboardRankItem> topStudents = studentStats.entrySet().stream()
                    .sorted(Map.Entry.<User, Long>comparingByValue().reversed())
                    .limit(5)
                    .map(e -> new DashboardRankItem(displayName(e.getKey()), e.getValue()))
                    .toList();
            model.addAttribute("topLecturers", List.<DashboardRankItem>of());
            model.addAttribute("topStudents", topStudents);
        }

        List<MentoringSession> recentSessions = sessions.stream()
                .sorted(Comparator.comparing(MentoringSession::getSessionTime).reversed())
                .limit(6)
                .toList();
        model.addAttribute("recentSessions", recentSessions);
    }

    private String displayName(User user) {
        if (user == null) return "—";
        if (user.getProfile() != null && user.getProfile().getFullName() != null && !user.getProfile().getFullName().isBlank()) {
            return user.getProfile().getFullName();
        }
        return user.getUsername();
    }

    public record DashboardRankItem(String name, Long totalSessions) {}
}
