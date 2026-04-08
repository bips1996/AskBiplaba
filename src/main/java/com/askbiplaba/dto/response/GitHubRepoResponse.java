package com.askbiplaba.dto.response;

public record GitHubRepoResponse(
        String name,
        String description,
        String content,
        String language,
        String source
) {
    public GitHubRepoResponse(String name, String description, String content, String language) {
        this(name, description, content, language, "github");
    }
}
