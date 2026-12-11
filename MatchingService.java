package com.smartplacement.service;

import com.smartplacement.dto.JobMatch;
import com.smartplacement.dto.StudentMatch;
import com.smartplacement.model.Job;
import com.smartplacement.model.Skill;
import com.smartplacement.model.Student;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MatchingService {

    private static final double SKILL_WEIGHT = 60.0;
    private static final double CGPA_WEIGHT = 20.0;
    private static final double BRANCH_WEIGHT = 10.0;
    private static final double BONUS_WEIGHT = 10.0;
    private static final int BONUS_SKILL_CAP = 5;

    /**
     * Core entry point: score a single (student, job) pair.
     * Returns a value in [0, 100], rounded to 1 decimal place.
     */
    public double computeMatchScore(Student student, Job job) {
        double skillScore = computeSkillScore(student, job);
        double cgpaScore = computeCgpaScore(student, job);
        double branchScore = computeBranchScore(student, job);
        double bonusScore = computeBonusScore(student, job);

        double total = skillScore + cgpaScore + branchScore + bonusScore;
        total = Math.min(100.0, Math.max(0.0, total));
        return Math.round(total * 10.0) / 10.0;
    }

    private double computeSkillScore(Student student, Job job) {
        Set<Skill> required = job.getRequiredSkills();
        if (required == null || required.isEmpty()) {
            return SKILL_WEIGHT;
        }
        Set<Skill> studentSkills = student.getSkills() == null ? Set.of() : student.getSkills();
        long matched = required.stream().filter(studentSkills::contains).count();
        return SKILL_WEIGHT * ((double) matched / required.size());
    }

    private double computeCgpaScore(Student student, Job job) {
        double minCgpa = job.getMinCgpa() == null ? 0.0 : job.getMinCgpa();
        double studentCgpa = student.getCgpa() == null ? 0.0 : student.getCgpa();

        if (minCgpa <= 0.0) {
            return CGPA_WEIGHT;
        }
        if (studentCgpa >= minCgpa) {
            return CGPA_WEIGHT;
        }
        double ratio = studentCgpa / minCgpa;
        return CGPA_WEIGHT * Math.max(0.0, ratio);
    }

    private double computeBranchScore(Student student, Job job) {
        String preferred = job.getPreferredBranch();
        if (preferred == null || preferred.isBlank() || preferred.equalsIgnoreCase("Any")) {
            return BRANCH_WEIGHT;
        }
        if (student.getBranch() != null && student.getBranch().equalsIgnoreCase(preferred)) {
            return BRANCH_WEIGHT;
        }
        return 0.0;
    }

    private double computeBonusScore(Student student, Job job) {
        Set<Skill> required = job.getRequiredSkills() == null ? Set.of() : job.getRequiredSkills();
        Set<Skill> studentSkills = student.getSkills() == null ? new HashSet<>() : new HashSet<>(student.getSkills());
        studentSkills.removeAll(required);

        int extraCount = Math.min(studentSkills.size(), BONUS_SKILL_CAP);
        return BONUS_WEIGHT * ((double) extraCount / BONUS_SKILL_CAP);
    }

    /**
     * Ranks every active job for one student, best match first.
     * Powers the student's "Recommended Jobs" dashboard.
     */
    public List<JobMatch> rankJobsForStudent(Student student, List<Job> activeJobs) {
        return activeJobs.stream()
                .map(job -> new JobMatch(job, computeMatchScore(student, job)))
                .sorted((a, b) -> Double.compare(b.matchScore(), a.matchScore()))
                .collect(Collectors.toList());
    }

    /**
     * Ranks a pool of candidate students for one job, best match first.
     * Powers the recruiter's "Ranked Candidates" screen.
     */
    public List<StudentMatch> rankStudentsForJob(Job job, List<Student> candidates) {
        List<StudentMatch> ranked = candidates.stream()
                .map(student -> new StudentMatch(student, computeMatchScore(student, job)))
                .sorted((a, b) -> Double.compare(b.matchScore(), a.matchScore()))
                .collect(Collectors.toList());
        return Collections.unmodifiableList(ranked);
    }
}
