package com.example.projectjavawed.controller;

import com.example.projectjavawed.service.AuthService;
import com.example.projectjavawed.web.dto.RegisterRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterRequest());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerSubmit(
            @Valid @ModelAttribute("form") RegisterRequest form,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }
        try {
            authService.register(form);
            return "redirect:/auth/login?registered";
        } catch (IllegalArgumentException ex) {
            String message = ex.getMessage();
            if ("Mật khẩu nhập lại không khớp".equals(message)) {
                bindingResult.rejectValue("confirmPassword", "password.mismatch", message);
            } else if ("Username đã tồn tại".equals(message)) {
                bindingResult.rejectValue("username", "username.exists", message);
            } else if (message != null && message.toLowerCase().contains("role")) {
                bindingResult.rejectValue("role", "role.invalid", message);
            } else {
                model.addAttribute("error", message);
            }
            return "auth/register";
        }
    }
}
