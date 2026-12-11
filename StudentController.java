package com.smartplacement.controller;

import com.smartplacement.dto.JobMatch;
import com.smartplacement.model.Application;
import com.smartplacement.model.Job;
import com.smartplacement.model.Skill;
import com.smartplacement.model.Student;
import com.smartplacement.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final StudentService studentService;
    private final JobService jobService;
    private final ApplicationService applicationService;
    private final MatchingService matchingService;
    private final SkillService skillService;

    public StudentController(StudentService studentService, JobService jobService,
                              ApplicationService applicationService, MatchingService matchingService,
                              SkillService skillService) {
        this.studentService = studentService;
        this.jobService = jobService;
        this.applicationService = applicationService;
        this.matchingService = matchingService;
        this.skillService = skillService;
    }

    /** Pulls the logged-in student out of the session, or null if not a student session. */
    private Student currentStudent(HttpSession session) {
        if (!"STUDENT".equals(session.getAttribute("role"))) return null;
        Long id = (Long) session.getAttribute("userId");
        return id == null ? null : studentService.getById(id).orElse(null);
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Student student = currentStudent(session);
        if (student == null) return "redirect:/student/login";

        List<Job> activeJobs = jobService.getActiveJobs();
        List<JobMatch> ranked = matchingService.rankJobsForStudent(student, activeJobs);

        model.addAttribute("student", student);
        model.addAttribute("topMatches", ranked.stream().limit(5).toList());
        return "student-dashboard";
    }

    @GetMapping("/profile")
    public String profileForm(HttpSession session, Model model) {
        Student student = currentStudent(session);
        if (student == null) return "redirect:/student/login";
        model.addAttribute("student", student);
        String skillsCsv = String.join(", ", student.getSkills().stream().map(Skill::getName).toList());
        model.addAttribute("skillsCsv", skillsCsv);
        return "student-profile";
    }

    @PostMapping("/profile")
    public String updateProfile(HttpSession session,
                                 @RequestParam String fullName,
                                 @RequestParam String branch,
                                 @RequestParam Double cgpa,
                                 @RequestParam(required = false) Integer graduationYear,
                                 @RequestParam(required = false) String resumeLink,
                                 @RequestParam(required = false) String skillsCsv) {
        Student student = currentStudent(session);
        if (student == null) return "redirect:/student/login";

        student.setFullName(fullName);
        student.setBranch(branch);
        student.setCgpa(cgpa);
        student.setGraduationYear(graduationYear);
        student.setResumeLink(resumeLink);

        Set<Skill> skills = skillService.resolveSkills(skillsCsv);
        student.setSkills(skills);

        studentService.updateProfile(student);
        return "redirect:/student/dashboard";
    }

    @GetMapping("/jobs")
    public String browseJobs(HttpSession session, Model model) {
        Student student = currentStudent(session);
        if (student == null) return "redirect:/student/login";

        List<Job> activeJobs = jobService.getActiveJobs();
        List<JobMatch> ranked = matchingService.rankJobsForStudent(student, activeJobs);
        model.addAttribute("matches", ranked);
        return "job-list";
    }

    @GetMapping("/jobs/{id}")
    public String jobDetail(@PathVariable Long id, HttpSession session, Model model) {
        Student student = currentStudent(session);
        if (student == null) return "redirect:/student/login";

        Job job = jobService.getJobById(id).orElse(null);
        if (job == null) return "redirect:/student/jobs";

        double score = matchingService.computeMatchScore(student, job);
        boolean alreadyApplied = applicationService.getApplicationsForStudent(student).stream()
                .anyMatch(a -> a.getJob().getId().equals(id));

        model.addAttribute("job", job);
        model.addAttribute("score", score);
        model.addAttribute("alreadyApplied", alreadyApplied);
        return "job-detail";
    }

    @PostMapping("/jobs/{id}/apply")
    public String applyToJob(@PathVariable Long id, HttpSession session, Model model) {
        Student student = currentStudent(session);
        if (student == null) return "redirect:/student/login";

        Job job = jobService.getJobById(id).orElse(null);
        if (job == null) return "redirect:/student/jobs";

        try {
            applicationService.apply(student, job);
        } catch (IllegalStateException ignored) {
        }
        return "redirect:/student/jobs/" + id;
    }

    @GetMapping("/applications")
    public String myApplications(HttpSession session, Model model) {
        Student student = currentStudent(session);
        if (student == null) return "redirect:/student/login";

        List<Application> applications = applicationService.getApplicationsForStudent(student);
        model.addAttribute("applications", applications);
        return "my-applications";
    }
}
