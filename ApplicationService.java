package com.smartplacement.service;

import com.smartplacement.model.*;
import com.smartplacement.repository.ApplicationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final MatchingService matchingService;

    public ApplicationService(ApplicationRepository applicationRepository, MatchingService matchingService) {
        this.applicationRepository = applicationRepository;
        this.matchingService = matchingService;
    }

    /**
     * Applies a student to a job. Throws if they've already applied - one
     * application per (student, job) pair, enforced both here and at the DB level.
     */
    public Application apply(Student student, Job job) {
        applicationRepository.findByStudentAndJob(student, job).ifPresent(a -> {
            throw new IllegalStateException("You have already applied to this job.");
        });

        Application application = new Application();
        application.setStudent(student);
        application.setJob(job);
        application.setMatchScore(matchingService.computeMatchScore(student, job));
        application.setStatus(ApplicationStatus.APPLIED);
        return applicationRepository.save(application);
    }

    public List<Application> getApplicationsForStudent(Student student) {
        return applicationRepository.findByStudent(student);
    }

    public List<Application> getApplicationsForJob(Job job) {
        return applicationRepository.findByJob(job);
    }

    public void updateStatus(Long applicationId, ApplicationStatus status) {
        applicationRepository.findById(applicationId).ifPresent(app -> {
            app.setStatus(status);
            applicationRepository.save(app);
        });
    }

    public Optional<Application> getById(Long id) {
        return applicationRepository.findById(id);
    }
}
