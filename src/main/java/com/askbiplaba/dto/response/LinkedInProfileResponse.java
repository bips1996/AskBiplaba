package com.askbiplaba.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Response DTO for LinkedIn profile data mapped to common format
 */
public record LinkedInProfileResponse(
        String name,
        String headline,
        String summary,
        String location,
        String email,
        List<Experience> experiences,
        List<Education> educations,
        List<String> skills,
        List<Project> projects,
        String source
) {
    /**
     * Constructor with default source value
     */
    public LinkedInProfileResponse(
            String name,
            String headline,
            String summary,
            String location,
            String email,
            List<Experience> experiences,
            List<Education> educations,
            List<String> skills,
            List<Project> projects
    ) {
        this(name, headline, summary, location, email, experiences, educations, skills, projects, "linkedin");
    }

    public record Experience(
            String company,
            String title,
            String location,
            String startDate,
            String endDate,
            String description,
            List<String> highlights
    ) {}

    public record Education(
            String school,
            String degree,
            String fieldOfStudy,
            String startDate,
            String endDate,
            String description
    ) {}

    public record Project(
            String name,
            String description,
            String url,
            List<String> technologies,
            String startDate,
            String endDate
    ) {}
}
