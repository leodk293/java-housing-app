package com.example.booking.controller;

import com.example.booking.model.Role;
import com.example.booking.service.UserService;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(
            @RequestParam @NotBlank String name,
            @RequestParam @Email String email,
            @RequestParam @NotBlank String password,
            @RequestParam Role role,
            Model model
    ) {
        try {
            if (role != Role.OWNER && role != Role.TENANT) {
                throw new IllegalArgumentException("Please register as an owner or tenant.");
            }
            userService.register(name, email, password, role);
            return "redirect:/login?registered";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("name", name);
            model.addAttribute("email", email);
            model.addAttribute("role", role);
            return "register";
        }
    }
}
