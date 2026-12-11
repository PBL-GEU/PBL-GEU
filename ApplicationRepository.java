package com.smartplacement.repository;

import com.smartplacement.model.Application;
import com.smartplacement.model.Job;
import com.smartplacement.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByStudent(Student student);
    List<Application> findByJob(Job job);
    Optional<Application> findByStudentAndJob(Student student, Job job);
    long countByJob(Job job);
}
