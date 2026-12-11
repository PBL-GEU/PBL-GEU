package com.smartplacement.repository;

import com.smartplacement.model.Job;
import com.smartplacement.model.Recruiter;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByActiveTrue();
    List<Job> findByRecruiter(Recruiter recruiter);
}
