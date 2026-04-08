package com.askbiplaba.service;

import com.askbiplaba.dto.response.GitHubRepoResponse;

import java.util.List;

public interface GitHubService {

    /**
     * Fetch all GitHub repositories for the authenticated user.
     * Excludes forks and archived repositories.
     * Fetches README content for each repository.
     *
     * @return list of repository data with README content
     */
    List<GitHubRepoResponse> fetchAllRepositories();
}
