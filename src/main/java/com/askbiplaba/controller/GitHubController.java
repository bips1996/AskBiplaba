package com.askbiplaba.controller;

import com.askbiplaba.dto.response.GitHubRepoResponse;
import com.askbiplaba.service.GitHubService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/github")
@RequiredArgsConstructor
public class GitHubController {

    private final GitHubService gitHubService;

    @GetMapping("/repositories")
    public ResponseEntity<List<GitHubRepoResponse>> fetchRepositories() {
        List<GitHubRepoResponse> repositories = gitHubService.fetchAllRepositories();
        return ResponseEntity.ok(repositories);
    }
}
