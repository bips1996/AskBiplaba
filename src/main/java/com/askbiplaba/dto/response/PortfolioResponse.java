package com.askbiplaba.dto.response;

import java.util.List;

/**
 * Response DTO for portfolio website data
 */
public record PortfolioResponse(
        String name,
        String title,
        String about,
        String yearsOfExperience,
        String projectsCount,
        String email,
        List<Project> projects,
        SkillSet skills,
        List<String> socialLinks,
        String source
) {
    /**
     * Constructor with default source value
     */
    public PortfolioResponse(
            String name,
            String title,
            String about,
            String yearsOfExperience,
            String projectsCount,
            String email,
            List<Project> projects,
            SkillSet skills,
            List<String> socialLinks
    ) {
        this(name, title, about, yearsOfExperience, projectsCount, email, projects, skills, socialLinks, "portfolio");
    }

    public record Project(
            String name,
            String description,
            List<String> technologies,
            String category
    ) {}

    public record SkillSet(
            List<Skill> languages,
            List<Skill> frameworks,
            List<Skill> infrastructure,
            List<Skill> databases
    ) {}

    public record Skill(
            String name,
            String proficiency
    ) {}
}
