package com.askbiplaba.service.impl;

import com.askbiplaba.dto.response.LinkedInProfileResponse;
import com.askbiplaba.exception.LinkedInDataException;
import com.askbiplaba.service.LinkedInService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LinkedInServiceImpl implements LinkedInService {

    private final ObjectMapper objectMapper;

    @Override
    public LinkedInProfileResponse loadProfile(File file) {
        log.info("Loading LinkedIn profile from file: {}", file.getName());
        try {
            JsonNode rootNode = objectMapper.readTree(file);
            return mapToProfileResponse(rootNode);
        } catch (IOException e) {
            log.error("Failed to read LinkedIn JSON file: {}", file.getName(), e);
            throw new LinkedInDataException("Failed to parse LinkedIn data from file: " + e.getMessage(), e);
        }
    }

    @Override
    public LinkedInProfileResponse loadProfile(InputStream inputStream) {
        log.info("Loading LinkedIn profile from input stream");
        try {
            JsonNode rootNode = objectMapper.readTree(inputStream);
            return mapToProfileResponse(rootNode);
        } catch (IOException e) {
            log.error("Failed to read LinkedIn JSON from input stream", e);
            throw new LinkedInDataException("Failed to parse LinkedIn data from stream: " + e.getMessage(), e);
        }
    }

    @Override
    public LinkedInProfileResponse loadProfile(String filePath) {
        log.info("Loading LinkedIn profile from path: {}", filePath);
        return loadProfile(new File(filePath));
    }

    /**
     * Maps JSON node to LinkedInProfileResponse
     */
    private LinkedInProfileResponse mapToProfileResponse(JsonNode rootNode) {
        try {
            // Extract basic information
            String name = getTextValue(rootNode, "name");
            String headline = getTextValue(rootNode, "headline");
            String summary = getTextValue(rootNode, "summary");
            String location = getTextValue(rootNode, "location");
            String email = getTextValue(rootNode, "email");

            // Extract experiences
            List<LinkedInProfileResponse.Experience> experiences = extractExperiences(rootNode.path("experience"));

            // Extract education
            List<LinkedInProfileResponse.Education> educations = extractEducation(rootNode.path("education"));

            // Extract skills
            List<String> skills = extractSkills(rootNode.path("skills"));

            // Extract projects/portfolio
            List<LinkedInProfileResponse.Project> projects = extractProjects(rootNode.path("projects"));

            log.info("Successfully mapped LinkedIn profile for: {}", name);
            log.debug("Profile contains {} experiences, {} education entries, {} skills, {} projects",
                    experiences.size(), educations.size(), skills.size(), projects.size());

            return new LinkedInProfileResponse(
                    name, headline, summary, location, email,
                    experiences, educations, skills, projects
            );

        } catch (Exception e) {
            log.error("Error mapping LinkedIn data to response", e);
            throw new LinkedInDataException("Failed to map LinkedIn data: " + e.getMessage(), e);
        }
    }

    private List<LinkedInProfileResponse.Experience> extractExperiences(JsonNode experienceNode) {
        List<LinkedInProfileResponse.Experience> experiences = new ArrayList<>();
        
        if (experienceNode.isArray()) {
            for (JsonNode node : experienceNode) {
                List<String> highlights = new ArrayList<>();
                JsonNode highlightsNode = node.path("highlights");
                if (highlightsNode.isArray()) {
                    highlightsNode.forEach(h -> highlights.add(h.asText()));
                }

                experiences.add(new LinkedInProfileResponse.Experience(
                        getTextValue(node, "company"),
                        getTextValue(node, "title"),
                        getTextValue(node, "location"),
                        getTextValue(node, "startDate"),
                        getTextValue(node, "endDate"),
                        getTextValue(node, "description"),
                        highlights
                ));
            }
        }
        
        return experiences;
    }

    private List<LinkedInProfileResponse.Education> extractEducation(JsonNode educationNode) {
        List<LinkedInProfileResponse.Education> educations = new ArrayList<>();
        
        if (educationNode.isArray()) {
            for (JsonNode node : educationNode) {
                educations.add(new LinkedInProfileResponse.Education(
                        getTextValue(node, "school"),
                        getTextValue(node, "degree"),
                        getTextValue(node, "fieldOfStudy"),
                        getTextValue(node, "startDate"),
                        getTextValue(node, "endDate"),
                        getTextValue(node, "description")
                ));
            }
        }
        
        return educations;
    }

    private List<String> extractSkills(JsonNode skillsNode) {
        List<String> skills = new ArrayList<>();
        
        if (skillsNode.isArray()) {
            skillsNode.forEach(skill -> {
                if (skill.isTextual()) {
                    skills.add(skill.asText());
                } else if (skill.isObject()) {
                    // Support both simple string array and object array with 'name' field
                    skills.add(getTextValue(skill, "name"));
                }
            });
        }
        
        return skills;
    }

    private List<LinkedInProfileResponse.Project> extractProjects(JsonNode projectsNode) {
        List<LinkedInProfileResponse.Project> projects = new ArrayList<>();
        
        if (projectsNode.isArray()) {
            for (JsonNode node : projectsNode) {
                List<String> technologies = new ArrayList<>();
                JsonNode techNode = node.path("technologies");
                if (techNode.isArray()) {
                    techNode.forEach(t -> technologies.add(t.asText()));
                }

                projects.add(new LinkedInProfileResponse.Project(
                        getTextValue(node, "name"),
                        getTextValue(node, "description"),
                        getTextValue(node, "url"),
                        technologies,
                        getTextValue(node, "startDate"),
                        getTextValue(node, "endDate")
                ));
            }
        }
        
        return projects;
    }

    /**
     * Safely extracts text value from JSON node, returns empty string if not found
     */
    private String getTextValue(JsonNode node, String fieldName) {
        JsonNode fieldNode = node.path(fieldName);
        return fieldNode.isMissingNode() ? "" : fieldNode.asText("");
    }
}
