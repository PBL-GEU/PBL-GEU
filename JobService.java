package com.smartplacement.service;

import com.smartplacement.model.Job;
import com.smartplacement.model.Recruiter;
import com.smartplacement.repository.JobRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public Job postJob(Job job) {
        return jobRepository.save(job);
    }

    public List<Job> getActiveJobs() {
        return jobRepository.findByActiveTrue();
    }

    public List<Job> getJobsByRecruiter(Recruiter recruiter) {
        return jobRepository.findByRecruiter(recruiter);
    }

    public Optional<Job> getJobById(Long id) {
        return jobRepository.findById(id);
    }

    public void closeJob(Long id) {
        jobRepository.findById(id).ifPresent(job -> {
            job.setActive(false);
            jobRepository.save(job);
        });
    }
}
