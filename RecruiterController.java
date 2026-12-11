package com.smartplacement.controller;

import com.smartplacement.dto.StudentMatch;
import com.smartplacement.model.*;
import com.smartplacement.repository.RecruiterRepository;
import com.smartplacement.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/recruiter")
public class RecruiterController {

    private final RecruiterRepository recruiterRepository;
    private final JobService jobService;
    private final ApplicationService applicationService;
    private final MatchingService matchingService;
    private final SkillService skillService;
    private final StudentService studentService;

    public RecruiterController(RecruiterRepository recruiterRepository, JobService jobService,
                                ApplicationService applicationService, MatchingService matchingService,
                                SkillService skillService, StudentService studentService) {
        this.recruiterRepository = recruiterRepository;
        this.jobService = jobService;
        this.applicationService = applicationService;
        this.matchingService = matchingService;
        this.skillService = skillService;
        this.studentService = studentService;
    }

    private Recruiter currentRecruiter(HttpSession session) {
        if (!"RECRUITER".equals(session.getAttribute("role"))) return null;
        Long id = (Long) session.getAttribute("userId");
        return id == null ? null : recruiterRepository.findById(id).orElse(null);
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Recruiter recruiter = currentRecruiter(session);
        if (recruiter == null) return "redirect:/recruiter/login";

        List<Job> jobs = jobService.getJobsByRecruiter(recruiter);
        model.addAttribute("recruiter", recruiter);
        model.addAttribute("jobs", jobs);
        return "recruiter-dashboard";
    }

    @GetMapping("/jobs/new")
    public String postJobForm(HttpSession session, Model model) {
        if (currentRecruiter(session) == null) return "redirect:/recruiter/login";
        model.addAttribute("job", new Job());
        return "post-job";
    }

    @PostMapping("/jobs/new")
    public String postJob(HttpSession session,
                           @RequestParam String title,
                           @RequestParam String description,
                           @RequestParam(required = false) String requiredSkillsCsv,
                           @RequestParam(required = false) Double minCgpa,
                           @RequestParam(required = false) String preferredBranch,
                           @RequestParam(required = false) String location) {
        Recruiter recruiter = currentRecruiter(session);
        if (recruiter == null) return "redirect:/recruiter/login";

        Job job = new Job();
        job.setTitle(title);
        job.setDescription(description);
        job.setRecruiter(recruiter);
        job.setRequiredSkills(skillService.resolveSkills(requiredSkillsCsv));
        job.setMinCgpa(minCgpa == null ? 0.0 : minCgpa);
        job.setPreferredBranch((preferredBranch == null || preferredBranch.isBlank()) ? "Any" : preferredBranch);
        job.setLocation(location);

        jobService.postJob(job);
        return "redirect:/recruiter/dashboard";
    }

    /** Ranks every registered student against this job so the recruiter can see best-fit candidates first. */
    @GetMapping("/jobs/{id}/candidates")
    public String rankedCandidates(@PathVariable Long id, HttpSession session, Model model) {
        Recruiter recruiter = currentRecruiter(session);
        if (recruiter == null) return "redirect:/recruiter/login";

        Job job = jobService.getJobById(id).orElse(null);
        if (job == null || !job.getRecruiter().getId().equals(recruiter.getId())) {
            return "redirect:/recruiter/dashboard";
        }

        List<Student> allStudents = studentService.getAllStudents();
        List<StudentMatch> ranked = matchingService.rankStudentsForJob(job, allStudents);

        Set<Long> appliedStudentIds = applicationService.getApplicationsForJob(job).stream()
                .map(a -> a.getStudent().getId())
                .collect(Collectors.toSet());

        model.addAttribute("job", job);
        model.addAttribute("ranked", ranked);
        model.addAttribute("appliedStudentIds", appliedStudentIds);
        return "view-candidates";
    }

    /** Shows the students who have actually applied, with status controls. */
    @GetMapping("/jobs/{id}/applicants")
    public String applicants(@PathVariable Long id, HttpSession session, Model model) {
        Recruiter recruiter = currentRecruiter(session);
        if (recruiter == null) return "redirect:/recruiter/login";

        Job job = jobService.getJobById(id).orElse(null);
        if (job == null || !job.getRecruiter().getId().equals(recruiter.getId())) {
            return "redirect:/recruiter/dashboard";
        }

        List<Application> applications = applicationService.getApplicationsForJob(job);
        model.addAttribute("job", job);
        model.addAttribute("applications", applications);
        model.addAttribute("statuses", ApplicationStatus.values());
        return "view-applicants";
    }

    @PostMapping("/applications/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam ApplicationStatus status,
                                @RequestParam Long jobId, HttpSession session) {
        if (currentRecruiter(session) == null) return "redirect:/recruiter/login";
        applicationService.updateStatus(id, status);
        return "redirect:/recruiter/jobs/" + jobId + "/applicants";
    }

    @PostMapping("/jobs/{id}/close")
    public String closeJob(@PathVariable Long id, HttpSession session) {
        if (currentRecruiter(session) == null) return "redirect:/recruiter/login";
        jobService.closeJob(id);
        return "redirect:/recruiter/dashboard";
    }
}
