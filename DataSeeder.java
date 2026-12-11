package com.smartplacement.config;

import com.smartplacement.model.*;
import com.smartplacement.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Seeds a new database with demo students, recruiters, and jobs on startup.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final RecruiterRepository recruiterRepository;
    private final JobRepository jobRepository;
    private final SkillRepository skillRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public DataSeeder(StudentRepository studentRepository, RecruiterRepository recruiterRepository,
                       JobRepository jobRepository, SkillRepository skillRepository) {
        this.studentRepository = studentRepository;
        this.recruiterRepository = recruiterRepository;
        this.jobRepository = jobRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public void run(String... args) {
        if (studentRepository.count() > 0) return;

        Skill java = skill("Java");
        Skill spring = skill("Spring Boot");
        Skill sql = skill("SQL");
        Skill python = skill("Python");
        Skill ml = skill("Machine Learning");
        Skill react = skill("React");
        Skill dsa = skill("Data Structures");
        Skill git = skill("Git");

        Student s1 = new Student();
        s1.setFullName("Aarav Sharma");
        s1.setEmail("aarav@student.edu");
        s1.setPassword(encoder.encode("password"));
        s1.setBranch("Computer Science");
        s1.setCgpa(8.4);
        s1.setGraduationYear(2026);
        s1.setSkills(Set.of(java, spring, sql, git));
        studentRepository.save(s1);

        Student s2 = new Student();
        s2.setFullName("Diya Patel");
        s2.setEmail("diya@student.edu");
        s2.setPassword(encoder.encode("password"));
        s2.setBranch("Information Technology");
        s2.setCgpa(7.6);
        s2.setGraduationYear(2026);
        s2.setSkills(Set.of(python, ml, sql));
        studentRepository.save(s2);

        Recruiter r1 = new Recruiter();
        r1.setContactPersonName("Neha Verma");
        r1.setEmail("hr@technova.com");
        r1.setPassword(encoder.encode("password"));
        r1.setCompanyName("TechNova Solutions");
        r1.setCompanyDescription("A mid-size product company building B2B SaaS tools.");
        recruiterRepository.save(r1);

        Job j1 = new Job();
        j1.setTitle("Backend Developer Intern");
        j1.setDescription("Work on REST APIs and services using Java and Spring Boot.");
        j1.setRecruiter(r1);
        j1.setRequiredSkills(Set.of(java, spring, sql));
        j1.setMinCgpa(7.0);
        j1.setPreferredBranch("Computer Science");
        j1.setLocation("Bengaluru");
        jobRepository.save(j1);

        Job j2 = new Job();
        j2.setTitle("Data Science Trainee");
        j2.setDescription("Assist in building and evaluating ML models on real datasets.");
        j2.setRecruiter(r1);
        j2.setRequiredSkills(Set.of(python, ml, sql));
        j2.setMinCgpa(7.5);
        j2.setPreferredBranch("Any");
        j2.setLocation("Remote");
        jobRepository.save(j2);

        Job j3 = new Job();
        j3.setTitle("Frontend Engineer");
        j3.setDescription("Build responsive UI features using React.");
        j3.setRecruiter(r1);
        j3.setRequiredSkills(Set.of(react, git, dsa));
        j3.setMinCgpa(6.5);
        j3.setPreferredBranch("Any");
        j3.setLocation("Hyderabad");
        jobRepository.save(j3);
    }

    private Skill skill(String name) {
        return skillRepository.findByNameIgnoreCase(name).orElseGet(() -> skillRepository.save(new Skill(name)));
    }
}
