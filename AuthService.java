package com.smartplacement.service;

import com.smartplacement.model.Recruiter;
import com.smartplacement.model.Student;
import com.smartplacement.repository.RecruiterRepository;
import com.smartplacement.repository.StudentRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Handles registration/login for both user types.
 * Passwords are always hashed with BCrypt before hitting the database -
 * plaintext passwords are never persisted or compared directly.
 */
@Service
public class AuthService {

    private final StudentRepository studentRepository;
    private final RecruiterRepository recruiterRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(StudentRepository studentRepository, RecruiterRepository recruiterRepository) {
        this.studentRepository = studentRepository;
        this.recruiterRepository = recruiterRepository;
    }

    public Student registerStudent(Student student) {
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        student.setPassword(passwordEncoder.encode(student.getPassword()));
        return studentRepository.save(student);
    }

    public Recruiter registerRecruiter(Recruiter recruiter) {
        if (recruiterRepository.existsByEmail(recruiter.getEmail())) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        recruiter.setPassword(passwordEncoder.encode(recruiter.getPassword()));
        return recruiterRepository.save(recruiter);
    }

    public Optional<Student> loginStudent(String email, String rawPassword) {
        return studentRepository.findByEmail(email)
                .filter(s -> passwordEncoder.matches(rawPassword, s.getPassword()));
    }

    public Optional<Recruiter> loginRecruiter(String email, String rawPassword) {
        return recruiterRepository.findByEmail(email)
                .filter(r -> passwordEncoder.matches(rawPassword, r.getPassword()));
    }
}
