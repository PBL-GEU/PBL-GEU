package com.smartplacement.service;

import com.smartplacement.model.Skill;
import com.smartplacement.repository.SkillRepository;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Resolves free-text skill names (typed by a student or recruiter, comma separated)
 * into managed Skill entities, creating new ones the first time a skill is seen.
 */
@Service
public class SkillService {

    private final SkillRepository skillRepository;

    public SkillService(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public Set<Skill> resolveSkills(String commaSeparatedNames) {
        if (commaSeparatedNames == null || commaSeparatedNames.isBlank()) {
            return new LinkedHashSet<>();
        }
        return Arrays.stream(commaSeparatedNames.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(this::findOrCreate)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Skill findOrCreate(String name) {
        return skillRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> skillRepository.save(new Skill(name)));
    }
}
