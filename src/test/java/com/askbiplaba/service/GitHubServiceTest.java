package com.askbiplaba.service;

import com.askbiplaba.dto.response.GitHubRepoResponse;
import com.askbiplaba.service.impl.GitHubServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GitHubServiceTest {

    private GitHubServiceImpl gitHubService;

    @BeforeEach
    void setUp() {
        String githubToken = System.getenv("GITHUB_TOKEN");
        String githubUsername = System.getenv("GITHUB_USERNAME");
        gitHubService = new GitHubServiceImpl(WebClient.builder(), githubToken, githubUsername);
    }

    @Test
    void fetchAllRepositories_shouldReturnStructuredList() {
        // This test requires a valid GITHUB_TOKEN environment variable
        // Skip if not available
        if (System.getenv("GITHUB_TOKEN") == null || System.getenv("GITHUB_TOKEN").isBlank()) {
            System.out.println("Skipping test: GITHUB_TOKEN not set");
            return;
        }

        List<GitHubRepoResponse> repos = gitHubService.fetchAllRepositories();
        
        assertNotNull(repos);
        System.out.println("Fetched " + repos.size() + " repositories");
        
        if (!repos.isEmpty()) {
            GitHubRepoResponse firstRepo = repos.get(0);
            assertNotNull(firstRepo.name());
            assertEquals("github", firstRepo.source());
            
            System.out.println("Sample repository:");
            System.out.println("  Name: " + firstRepo.name());
            System.out.println("  Description: " + firstRepo.description());
            System.out.println("  Language: " + firstRepo.language());
            System.out.println("  README length: " + 
                (firstRepo.content() != null ? firstRepo.content().length() : 0) + " chars");
        }
    }

    @Test
    void gitHubRepoResponse_shouldHaveGithubSource() {
        GitHubRepoResponse response = new GitHubRepoResponse(
                "test-repo",
                "Test description",
                "README content",
                "Java"
        );
        
        assertEquals("github", response.source());
        assertEquals("test-repo", response.name());
        assertEquals("Test description", response.description());
        assertEquals("README content", response.content());
        assertEquals("Java", response.language());
    }
}
