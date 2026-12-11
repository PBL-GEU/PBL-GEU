package com.smartplacement.controller;

import com.smartplacement.model.Recruiter;
import com.smartplacement.model.Student;
import com.smartplacement.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final AuthService authService;

    private static final String ADMIN_EMAIL = "admin@campus.edu";
    private static final String ADMIN_PASSWORD = "admin123";

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/student/register")
    public String studentRegisterForm(Model model) {
        model.addAttribute("student", new Student());
        return "student-register";
    }

    @PostMapping("/student/register")
    public String studentRegister(@ModelAttribute Student student, Model model) {
        try {
            authService.registerStudent(student);
            model.addAttribute("message", "Registration successful. Please log in.");
            return "student-login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("student", student);
            return "student-register";
        }
    }

    @GetMapping("/student/login")
    public String studentLoginForm() {
        return "student-login";
    }

    @PostMapping("/student/login")
    public String studentLogin(@RequestParam String email, @RequestParam String password,
                                HttpSession session, Model model) {
        return authService.loginStudent(email, password)
                .map(student -> {
                    session.setAttribute("role", "STUDENT");
                    session.setAttribute("userId", student.getId());
                    return "redirect:/student/dashboard";
                })
                .orElseGet(() -> {
                    model.addAttribute("error", "Invalid email or password.");
                    return "student-login";
                });
    }

    @GetMapping("/recruiter/register")
    public String recruiterRegisterForm(Model model) {
        model.addAttribute("recruiter", new Recruiter());
        return "recruiter-register";
    }

    @PostMapping("/recruiter/register")
    public String recruiterRegister(@ModelAttribute Recruiter recruiter, Model model) {
        try {
            authService.registerRecruiter(recruiter);
            model.addAttribute("message", "Registration successful. Please log in.");
            return "recruiter-login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("recruiter", recruiter);
            return "recruiter-register";
        }
    }

    @GetMapping("/recruiter/login")
    public String recruiterLoginForm() {
        return "recruiter-login";
    }

    @PostMapping("/recruiter/login")
    public String recruiterLogin(@RequestParam String email, @RequestParam String password,
                                  HttpSession session, Model model) {
        return authService.loginRecruiter(email, password)
                .map(recruiter -> {
                    session.setAttribute("role", "RECRUITER");
                    session.setAttribute("userId", recruiter.getId());
                    return "redirect:/recruiter/dashboard";
                })
                .orElseGet(() -> {
                    model.addAttribute("error", "Invalid email or password.");
                    return "recruiter-login";
                });
    }

    @GetMapping("/admin/login")
    public String adminLoginForm() {
        return "admin-login";
    }

    @PostMapping("/admin/login")
    public String adminLogin(@RequestParam String email, @RequestParam String password,
                              HttpSession session, Model model) {
        if (ADMIN_EMAIL.equals(email) && ADMIN_PASSWORD.equals(password)) {
            session.setAttribute("role", "ADMIN");
            return "redirect:/admin/dashboard";
        }
        model.addAttribute("error", "Invalid admin credentials.");
        return "admin-login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
