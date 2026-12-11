package com.smartplacement.dto;

import com.smartplacement.model.Student;

/**
 * Read-only pairing of a Student with a computed match percentage for one job.
 * Used by recruiters to rank candidates.
 */
public record StudentMatch(Student student, double matchScore) {}
