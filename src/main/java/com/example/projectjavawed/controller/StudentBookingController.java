package com.example.projectjavawed.controller;

import com.example.projectjavawed.model.entity.MentoringSession;
import com.example.projectjavawed.model.entity.User;
import com.example.projectjavawed.model.enums.MentoringSessionStatus;
import com.example.projectjavawed.model.enums.UserRole;
import com.example.projectjavawed.repository.DepartmentRepository;
import com.example.projectjavawed.repository.MentoringSessionRepository;
import com.example.projectjavawed.repository.UserRepository;
import com.example.projectjavawed.web.dto.BookingRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Controller
@RequestMapping("/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentBookingController {

    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final MentoringSessionRepository mentoringSessionRepository;

    public StudentBookingController(
            DepartmentRepository departmentRepository,
            UserRepository userRepository,
            MentoringSessionRepository mentoringSessionRepository
    ) {
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.mentoringSessionRepository = mentoringSessionRepository;
    }

    @GetMapping("/book")
    public String form(Model model) {
        model.addAttribute("departments", departmentRepository.findAll());
        model.addAttribute("lecturers", java.util.List.of());
        model.addAttribute("form", new BookingRequest());
        return "student/book";
    }

    @PostMapping("/book/preview")
    public String preview(@ModelAttribute("form") BookingRequest form, Model model) {
        model.addAttribute("departments", departmentRepository.findAll());
        if (form.getDepartmentId() != null) {
            model.addAttribute("lecturers",
                    userRepository.findLecturersByDepartment(UserRole.lecturer, form.getDepartmentId()));
        } else {
            model.addAttribute("lecturers", java.util.List.of());
        }
        model.addAttribute("form", form);
        return "student/book";
    }

    @PostMapping("/book")
    public String submit(
            Authentication authentication,
            @Valid @ModelAttribute("form") BookingRequest form,
            BindingResult bindingResult,
            Model model
    ) {
        model.addAttribute("departments", departmentRepository.findAll());
        model.addAttribute("lecturers",
                form.getDepartmentId() == null
                        ? java.util.List.of()
                        : userRepository.findLecturersByDepartment(UserRole.lecturer, form.getDepartmentId()));

        if (bindingResult.hasErrors()) return "student/book";

        LocalDateTime time;
        try {
            time = LocalDateTime.parse(form.getSessionTime());
        } catch (Exception ex) {
            bindingResult.rejectValue("sessionTime", "time.invalid", "Ngày/giờ không hợp lệ");
            return "student/book";
        }

        User student = userRepository.findByUsername(authentication.getName()).orElseThrow();
        User lecturer = userRepository.findById(form.getLecturerId()).orElseThrow();
        if (lecturer.getRole() != UserRole.lecturer) {
            bindingResult.rejectValue("lecturerId", "lecturer.invalid", "Giảng viên không hợp lệ");
            return "student/book";
        }

        boolean lecturerConflict = mentoringSessionRepository.findByLecturerAndSessionTime(lecturer, time)
                .map(s -> s.getStatus() != MentoringSessionStatus.cancelled)
                .orElse(false);
        if (lecturerConflict) {
            bindingResult.rejectValue("sessionTime", "time.conflict", "Giảng viên đã có lịch tại thời điểm này");
            return "student/book";
        }

        // chống trùng lịch của chính sinh viên (CORE-05 xung đột tài nguyên)
        boolean studentConflict = mentoringSessionRepository.findByStudent(student).stream()
                .anyMatch(s -> s.getStatus() != MentoringSessionStatus.cancelled && s.getSessionTime().equals(time));
        if (studentConflict) {
            bindingResult.rejectValue("sessionTime", "time.conflict.student", "Bạn đã có lịch tư vấn tại thời điểm này");
            return "student/book";
        }

        MentoringSession session = new MentoringSession();
        session.setStudent(student);
        session.setLecturer(lecturer);
        session.setSessionTime(time);
        session.setStatus(MentoringSessionStatus.pending);
        mentoringSessionRepository.save(session);

        return "redirect:/student/history?created";
    }

    @PostMapping("/history/{id}/cancel")
    public String cancelBooking(Authentication authentication, @PathVariable Long id) {
        User student = userRepository.findByUsername(authentication.getName()).orElseThrow();
        MentoringSession s = mentoringSessionRepository.findById(id).orElseThrow();
        if (!s.getStudent().getId().equals(student.getId())) {
            return "redirect:/error/403";
        }
        LocalDateTime deadline = LocalDateTime.now().plus(24, ChronoUnit.HOURS);
        if (s.getSessionTime().isBefore(deadline)) {
            return "redirect:/student/history?cancelTooLate";
        }
        if (s.getStatus() == MentoringSessionStatus.pending || s.getStatus() == MentoringSessionStatus.confirmed) {
            s.setStatus(MentoringSessionStatus.cancelled);
            mentoringSessionRepository.save(s);
        }
        return "redirect:/student/history?cancelled";
    }
}

