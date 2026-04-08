package com.askbiplaba.service.impl;

import com.askbiplaba.dto.response.GitHubRepoResponse;
import com.askbiplaba.exception.GitHubApiException;
import com.askbiplaba.service.GitHubService;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Slf4j
@Service
public class GitHubServiceImpl implements GitHubService {

    private static final String GITHUB_API_BASE_URL = "https://api.github.com";
    private static final String USER_REPOS_ENDPOINT = "/user/repos";
    private static final String USERS_REPOS_ENDPOINT = "/users/{username}/repos";
    private static final String README_ENDPOINT = "/repos/{owner}/{repo}/readme";
    private static final int PER_PAGE = 100;

    private final WebClient webClient;
    private final String githubUsername;

    public GitHubServiceImpl(
            WebClient.Builder webClientBuilder,
            @Value("${GITHUB_TOKEN:}") String githubToken,
            @Value("${GITHUB_USERNAME:}") String githubUsername) {
        
        this.githubUsername = githubUsername;
        
        if (githubToken == null || githubToken.isBlank()) {
            log.warn("GITHUB_TOKEN not set. GitHub API requests may fail or be rate-limited.");
        }
        
        if (githubUsername != null && !githubUsername.isBlank()) {
            log.info("GitHub API configured for username: {}", githubUsername);
        }
        
        WebClient.Builder builder = webClientBuilder
                .baseUrl(GITHUB_API_BASE_URL)
                .defaultHeader("Accept", "application/vnd.github+json")
                .defaultHeader("X-GitHub-Api-Version", "2022-11-28");
        
        if (githubToken != null && !githubToken.isBlank()) {
            builder.defaultHeader("Authorization", "Bearer " + githubToken);
            log.info("GitHub API configured with authentication token");
        }
        
        this.webClient = builder.build();
    }

    @Override
    public List<GitHubRepoResponse> fetchAllRepositories() {
        String logUser = (githubUsername != null && !githubUsername.isBlank()) 
                ? githubUsername : "authenticated user";
        log.info("Fetching all GitHub repositories for {}", logUser);
        
        try {
            List<JsonNode> allRepos = fetchAllReposWithPagination();
            log.info("Fetched {} repositories from GitHub", allRepos.size());
            
            List<JsonNode> filteredRepos = filterRepositories(allRepos);
            log.info("After filtering (excluding forks and archived): {} repositories", filteredRepos.size());
            
            List<GitHubRepoResponse> responses = new ArrayList<>();
            for (JsonNode repo : filteredRepos) {
                GitHubRepoResponse response = buildRepoResponse(repo);
                responses.add(response);
            }
            
            log.info("Successfully processed {} repositories", responses.size());
            return responses;
            
        } catch (WebClientResponseException e) {
            log.error("GitHub API error: {} - {}", e.getStatusCode(), e.getMessage());
            throw new GitHubApiException(
                    "Failed to fetch repositories from GitHub: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Unexpected error fetching GitHub repositories", e);
            throw new GitHubApiException(
                    "Unexpected error: " + e.getMessage(), e);
        }
    }

    private List<JsonNode> fetchAllReposWithPagination() {
        List<JsonNode> allRepos = new ArrayList<>();
        int page = 1;
        boolean hasMore = true;
        
        // Use /users/{username}/repos if username is provided, otherwise /user/repos
        boolean useAuthenticatedEndpoint = githubUsername == null || githubUsername.isBlank();
        
        while (hasMore) {
            final int currentPage = page;
            log.debug("Fetching page {} of repositories", currentPage);
            
            JsonNode reposPage;
            if (useAuthenticatedEndpoint) {
                reposPage = webClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path(USER_REPOS_ENDPOINT)
                                .queryParam("page", currentPage)
                                .queryParam("per_page", PER_PAGE)
                                .queryParam("sort", "updated")
                                .build())
                        .retrieve()
                        .bodyToMono(JsonNode.class)
                        .block();
            } else {
                reposPage = webClient.get()
                        .uri(USERS_REPOS_ENDPOINT + "?page={page}&per_page={perPage}&sort=updated", 
                                githubUsername, currentPage, PER_PAGE)
                        .retrieve()
                        .bodyToMono(JsonNode.class)
                        .block();
            }
            
            if (reposPage != null && reposPage.isArray() && reposPage.size() > 0) {
                reposPage.forEach(allRepos::add);
                log.debug("Fetched {} repositories on page {}", reposPage.size(), currentPage);
                
                // If we got fewer than PER_PAGE, we've reached the end
                hasMore = reposPage.size() == PER_PAGE;
                page++;
            } else {
                hasMore = false;
            }
        }
        
        return allRepos;
    }

    private List<JsonNode> filterRepositories(List<JsonNode> repos) {
        return repos.stream()
                .filter(repo -> !repo.path("fork").asBoolean(false))
                .filter(repo -> !repo.path("archived").asBoolean(false))
                .toList();
    }

    private GitHubRepoResponse buildRepoResponse(JsonNode repo) {
        String name = repo.path("name").asText();
        String owner = repo.path("owner").path("login").asText();
        String description = repo.path("description").asText(null);
        String language = repo.path("language").asText(null);
        
        log.debug("Processing repository: {}/{}", owner, name);
        
        String readmeContent = fetchReadme(owner, name);
        
        return new GitHubRepoResponse(name, description, readmeContent, language);
    }

    private String fetchReadme(String owner, String repoName) {
        try {
            JsonNode readmeNode = webClient.get()
                    .uri(README_ENDPOINT, owner, repoName)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            if (readmeNode != null && readmeNode.has("content")) {
                String encodedContent = readmeNode.get("content").asText();
                // GitHub returns base64 encoded content with newlines
                String cleanedEncoded = encodedContent.replaceAll("\\s", "");
                String decodedContent = new String(
                        Base64.getDecoder().decode(cleanedEncoded),
                        StandardCharsets.UTF_8
                );
                log.debug("Fetched README for {}/{} ({} characters)", 
                        owner, repoName, decodedContent.length());
                return decodedContent.trim();
            }
        } catch (WebClientResponseException.NotFound e) {
            log.debug("README not found for {}/{}", owner, repoName);
        } catch (Exception e) {
            log.warn("Failed to fetch README for {}/{}: {}", owner, repoName, e.getMessage());
        }
        return "";
    }
}
