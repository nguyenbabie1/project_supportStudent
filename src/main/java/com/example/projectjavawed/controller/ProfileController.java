package com.example.projectjavawed.controller;

import com.example.projectjavawed.model.entity.Department;
import com.example.projectjavawed.model.entity.Lecturer;
import com.example.projectjavawed.model.entity.User;
import com.example.projectjavawed.model.entity.UserProfile;
import com.example.projectjavawed.model.enums.UserRole;
import com.example.projectjavawed.repository.DepartmentRepository;
import com.example.projectjavawed.repository.UserRepository;
import com.example.projectjavawed.web.dto.ProfileUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/me")
public class ProfileController {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;

    public ProfileController(UserRepository userRepository, DepartmentRepository departmentRepository) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
    }

    @GetMapping("/profile")
    @Transactional(readOnly = true)
    public String profile(Authentication authentication, Model model) {
        String username = authentication.getName();
        var user = requireUser(username);

        ProfileUpdateRequest form = new ProfileUpdateRequest();
        if (user.getProfile() != null) {
            form.setFullName(user.getProfile().getFullName());
            form.setEmail(user.getProfile().getEmail());
            form.setPhone(user.getProfile().getPhone());
            if (user.getProfile().getDepartment() != null) {
                form.setDepartmentId(user.getProfile().getDepartment().getId());
            }
        }
        if (user.getLecturer() != null) {
            form.setSpecialization(user.getLecturer().getSpecialization());
        }

        model.addAttribute("user", user);
        model.addAttribute("departments", departmentRepository.findAll());
        model.addAttribute("form", form);
        return "me/profile";
    }

    @PostMapping("/profile")
    @Transactional
    public String update(
            Authentication authentication,
            @Valid @ModelAttribute("form") ProfileUpdateRequest form,
            BindingResult bindingResult,
            Model model
    ) {
        String username = authentication.getName();
        if (bindingResult.hasErrors()) {
            model.addAttribute("user", requireUser(username));
            model.addAttribute("departments", departmentRepository.findAll());
            return "me/profile";
        }
        updateProfile(username, form);
        return "redirect:/me/profile?saved";
    }

    private User requireUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy user"));
    }

    private void updateProfile(String username, ProfileUpdateRequest req) {
        User user = requireUser(username);

        UserProfile profile = user.getProfile();
        if (profile == null) {
            profile = new UserProfile();
            profile.setUser(user);
            user.setProfile(profile);
        }

        profile.setFullName(req.getFullName());
        profile.setEmail(req.getEmail());
        profile.setPhone(req.getPhone());

        if (req.getDepartmentId() != null) {
            Department d = departmentRepository.findById(req.getDepartmentId())
                    .orElseThrow(() -> new IllegalArgumentException("Department không hợp lệ"));
            profile.setDepartment(d);
        } else {
            profile.setDepartment(null);
        }

        if (user.getRole() == UserRole.lecturer) {
            Lecturer lecturer = user.getLecturer();
            if (lecturer == null) {
                lecturer = new Lecturer();
                lecturer.setUser(user);
                user.setLecturer(lecturer);
            }
            lecturer.setSpecialization(req.getSpecialization());
        }

        userRepository.save(user);
    }
}

