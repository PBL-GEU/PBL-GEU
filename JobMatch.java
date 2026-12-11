package com.smartplacement.dto;

import com.smartplacement.model.Job;

/**
 * Read-only pairing of a Job with a computed match percentage for one student.
 * Using a record keeps this an immutable, self-explanatory result object.
 */
public record JobMatch(Job job, double matchScore) {}
