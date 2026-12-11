package com.smartplacement.controller;

import com.smartplacement.model.Application;
import com.smartplacement.model.ApplicationStatus;
import com.smartplacement.repository.ApplicationRepository;
import com.smartplacement.repository.JobRepository;
import com.smartplacement.repository.RecruiterRepository;
import com.smartplacement.repository.StudentRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class AdminController {

    private final StudentRepository studentRepository;
    private final RecruiterRepository recruiterRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;

    public AdminController(StudentRepository studentRepository, RecruiterRepository recruiterRepository,
                            JobRepository jobRepository, ApplicationRepository applicationRepository) {
        this.studentRepository = studentRepository;
        this.recruiterRepository = recruiterRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!"ADMIN".equals(session.getAttribute("role"))) return "redirect:/admin/login";

        List<Application> allApplications = applicationRepository.findAll();
        long selected = allApplications.stream().filter(a -> a.getStatus() == ApplicationStatus.SELECTED).count();

        model.addAttribute("totalStudents", studentRepository.count());
        model.addAttribute("totalRecruiters", recruiterRepository.count());
        model.addAttribute("totalJobs", jobRepository.count());
        model.addAttribute("totalApplications", allApplications.size());
        model.addAttribute("totalSelected", selected);
        model.addAttribute("recentApplications", allApplications.stream()
                .sorted((a, b) -> b.getAppliedDate().compareTo(a.getAppliedDate()))
                .limit(15)
                .toList());
        return "admin-dashboard";
    }
}
