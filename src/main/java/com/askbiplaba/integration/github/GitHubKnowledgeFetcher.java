package com.askbiplaba.integration.github;

import com.askbiplaba.config.DataSyncProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static com.askbiplaba.config.DataSyncConfig.EXTERNAL_WEB_CLIENT;

@Component
public class GitHubKnowledgeFetcher {

    private static final Logger log = LoggerFactory.getLogger(GitHubKnowledgeFetcher.class);

    private final WebClient externalWebClient;
    private final ObjectMapper objectMapper;

    public GitHubKnowledgeFetcher(@Qualifier(EXTERNAL_WEB_CLIENT) WebClient externalWebClient,
                                  ObjectMapper objectMapper) {
        this.externalWebClient = externalWebClient;
        this.objectMapper = objectMapper;
    }

    public String fetchAsMarkdown(DataSyncProperties props) {
        String user = props.getGithubUsername();
        if (user == null || user.isBlank()) {
            throw new IllegalArgumentException("datasync.github-username is required");
        }
        String login = user.strip();

        String userJson = getJsonFromUrl(props, "https://api.github.com/users/" + login);
        int per = Math.min(100, Math.max(1, props.getGithubReposListPageSize()));
        String reposJson = getJsonFromUrl(props, uriReposPage(login, 1, per));

        try {
            JsonNode u = objectMapper.readTree(userJson);
            StringBuilder md = new StringBuilder();
            md.append("# GitHub knowledge: ").append(login).append("\n\n");
            md.append("## Profile\n\n");
            md.append("- **Name:** ").append(u.path("name").asText("")).append("\n");
            md.append("- **Bio:** ").append(u.path("bio").asText("")).append("\n");
            md.append("- **Company:** ").append(u.path("company").asText("")).append("\n");
            md.append("- **Location:** ").append(u.path("location").asText("")).append("\n");
            md.append("- **Blog:** ").append(u.path("blog").asText("")).append("\n");
            md.append("- **Public repos:** ").append(u.path("public_repos").asText("")).append("\n");
            md.append("- **Followers / Following:** ")
                    .append(u.path("followers").asText("")).append(" / ")
                    .append(u.path("following").asText("")).append("\n");
            md.append("- **Profile:** ").append(u.path("html_url").asText("")).append("\n\n");

            List<JsonNode> repoNodes = new ArrayList<>();
            JsonNode repos = objectMapper.readTree(reposJson);
            if (repos.isArray()) {
                for (JsonNode r : repos) {
                    if (!r.path("fork").asBoolean(false)) {
                        repoNodes.add(r);
                    }
                }
            }
            repoNodes.sort((a, b) -> Integer.compare(
                    b.path("stargazers_count").asInt(0),
                    a.path("stargazers_count").asInt(0)));

            int detailLimit = Math.max(1, props.getGithubReposToDetail());
            md.append("## Repositories (detailed top ").append(Math.min(detailLimit, repoNodes.size()))
                    .append(" non-fork repos by ⭐ stars — README + commits + PRs)\n\n");

            int count = 0;
            for (JsonNode r : repoNodes) {
                if (count >= detailLimit) {
                    break;
                }
                String owner = r.path("owner").path("login").asText(login);
                String name = r.path("name").asText("");
                String fullName = r.path("full_name").asText(owner + "/" + name);
                md.append("### ").append(fullName).append("\n\n");
                md.append("- **Description:** ").append(r.path("description").asText("")).append("\n");
                md.append("- **Language:** ").append(r.path("language").asText("n/a")).append("\n");
                md.append("- **Default branch:** ").append(r.path("default_branch").asText("main")).append("\n");
                md.append("- **Stars / Forks (network):** ")
                        .append(r.path("stargazers_count").asText("0")).append(" / ")
                        .append(r.path("forks_count").asText("0")).append("\n");
                md.append("- **Open issues:** ").append(r.path("open_issues_count").asText("0")).append("\n");
                md.append("- **Homepage:** ").append(r.path("homepage").asText("")).append("\n");
                md.append("- **URL:** ").append(r.path("html_url").asText("")).append("\n");
                md.append("- **Topics:** ").append(topicsLine(r.path("topics"))).append("\n\n");

                String branch = r.path("default_branch").asText("main");

                appendReadmeSection(md, owner, name, props);
                throttle(props);
                appendCommitsSection(md, owner, name, branch, props);
                throttle(props);
                appendPullRequestsSection(md, owner, name, props);
                throttle(props);

                md.append("\n---\n\n");
                count++;
            }

            if (repoNodes.size() > detailLimit) {
                md.append("\n> ").append(repoNodes.size() - detailLimit)
                        .append(" more repos omitted (raise `datasync.github-repos-to-detail`).\n");
            }

            return md.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to build GitHub markdown", e);
        }
    }

    private void appendReadmeSection(StringBuilder md, String owner, String repo, DataSyncProperties props) {
        md.append("#### README (default branch, truncated)\n\n");
        String raw = getReadmeRaw(owner, repo, props);
        if (raw == null || raw.isBlank()) {
            md.append("_No README or not accessible._\n\n");
            return;
        }
        int max = Math.max(500, props.getGithubReadmeMaxChars());
        String body = raw.length() > max ? raw.substring(0, max) + "\n\n…(truncated)" : raw;
        md.append(body.strip().replace("\r\n", "\n")).append("\n\n");
    }

    private void appendCommitsSection(StringBuilder md, String owner, String repo, String branch, DataSyncProperties props) {
        md.append("#### Recent commits (").append(props.getGithubCommitsPerRepo()).append(" max)\n\n");
        int per = Math.max(1, Math.min(100, props.getGithubCommitsPerRepo()));
        String branchEncoded = URLEncoder.encode(branch, StandardCharsets.UTF_8);
        String url = "https://api.github.com/repos/" + owner + "/" + repo + "/commits?per_page=" + per + "&sha=" + branchEncoded;
        String json = getJsonOrNull(props, url);
        if (json == null) {
            md.append("_Commits not available._\n\n");
            return;
        }
        try {
            JsonNode arr = objectMapper.readTree(json);
            if (!arr.isArray() || arr.isEmpty()) {
                md.append("_No commits returned._\n\n");
                return;
            }
            for (JsonNode c : arr) {
                String sha = c.path("sha").asText("");
                String shortSha = sha.length() > 7 ? sha.substring(0, 7) : sha;
                JsonNode commit = c.path("commit");
                String msg = commit.path("message").asText("").replace("\r\n", " ").replace("\n", " ");
                msg = trimMessage(msg, props.getGithubCommitMessageMaxChars());
                String date = commit.path("author").path("date").asText("");
                String author = c.path("author").path("login").asText(
                        commit.path("author").path("name").asText(""));
                md.append("- `").append(shortSha).append("` **").append(escapeMd(author)).append("** ")
                        .append(escapeMd(date)).append(" — ").append(escapeMd(msg)).append("\n");
            }
            md.append("\n");
        } catch (Exception e) {
            md.append("_Failed to parse commits._\n\n");
            log.debug("Commits parse error", e);
        }
    }

    private void appendPullRequestsSection(StringBuilder md, String owner, String repo, DataSyncProperties props) {
        boolean mergedOnly = props.isGithubPullsOnlyMerged();
        int want = Math.max(1, Math.min(100, props.getGithubPullsPerRepo()));
        int fetch = Math.min(100, mergedOnly ? Math.min(100, want * 4) : want);
        md.append("#### Pull requests (up to ").append(want).append(mergedOnly ? ", **merged only**" : ", all states")
                .append(")\n\n");
        String url = "https://api.github.com/repos/" + owner + "/" + repo
                + "/pulls?state=all&per_page=" + fetch + "&sort=updated&direction=desc";
        String json = getJsonOrNull(props, url);
        if (json == null) {
            md.append("_Pull requests not available._\n\n");
            return;
        }
        try {
            JsonNode arr = objectMapper.readTree(json);
            if (!arr.isArray() || arr.isEmpty()) {
                md.append("_No pull requests returned._\n\n");
                return;
            }
            int written = 0;
            for (JsonNode pr : arr) {
                if (written >= want) {
                    break;
                }
                String merged = pr.path("merged_at").asText("");
                if (mergedOnly && merged.isBlank()) {
                    continue;
                }
                int num = pr.path("number").asInt(0);
                String title = pr.path("title").asText("");
                String state = pr.path("state").asText("");
                String user = pr.path("user").path("login").asText("");
                String html = pr.path("html_url").asText("");
                String body = pr.path("body").asText("");
                body = trimMessage(body.replace("\r\n", " ").replace("\n", " "),
                        props.getGithubPullBodyMaxChars());
                md.append("- **#").append(num).append("** [").append(escapeMd(state)).append("] ")
                        .append(escapeMd(title)).append(" — @").append(escapeMd(user));
                if (!merged.isBlank()) {
                    md.append(" — merged ").append(escapeMd(merged));
                }
                md.append("\n  - ").append(html).append("\n");
                if (!body.isBlank()) {
                    md.append("  - _").append(escapeMd(body)).append("_\n");
                }
                written++;
            }
            if (written == 0) {
                md.append("_No merged pull requests in this window._\n");
            }
            md.append("\n");
        } catch (Exception e) {
            md.append("_Failed to parse pull requests._\n\n");
            log.debug("PRs parse error", e);
        }
    }

    private static String topicsLine(JsonNode topics) {
        if (!topics.isArray() || topics.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (JsonNode t : topics) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(t.asText(""));
        }
        return sb.toString();
    }

    private String getReadmeRaw(String owner, String repo, DataSyncProperties props) {
        try {
            return externalWebClient.get()
                    .uri("https://api.github.com/repos/{owner}/{repo}/readme", owner, repo)
                    .headers(h -> addGithubAuth(h, props))
                    .accept(MediaType.parseMediaType("application/vnd.github.raw"))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (WebClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                return null;
            }
            log.warn("README {} {}: {}", owner, repo, e.getStatusCode());
            return null;
        }
    }

    private String getJsonFromUrl(DataSyncProperties props, String absoluteUrl) {
        try {
            return externalWebClient.get()
                    .uri(URI.create(absoluteUrl))
                    .headers(h -> addGithubAuth(h, props))
                    .accept(MediaType.parseMediaType("application/vnd.github+json"))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (WebClientResponseException e) {
            log.error("GitHub API {}: {}", absoluteUrl, e.getResponseBodyAsString());
            throw new IllegalStateException("GitHub request failed: " + e.getStatusCode(), e);
        }
    }

    private String getJsonOrNull(DataSyncProperties props, String absoluteUrl) {
        try {
            return externalWebClient.get()
                    .uri(URI.create(absoluteUrl))
                    .headers(h -> addGithubAuth(h, props))
                    .accept(MediaType.parseMediaType("application/vnd.github+json"))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (WebClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                return null;
            }
            log.warn("GitHub optional GET {}: {}", absoluteUrl, e.getStatusCode());
            return null;
        }
    }

    private static String uriReposPage(String login, int page, int perPage) {
        return "https://api.github.com/users/" + login + "/repos?per_page=" + perPage + "&page=" + page
                + "&sort=pushed&type=owner";
    }

    private static void addGithubAuth(HttpHeaders h, DataSyncProperties props) {
        String token = props.getGithubToken();
        if (token != null && !token.isBlank()) {
            h.setBearerAuth(token.strip());
        }
    }

    private static void throttle(DataSyncProperties props) {
        long ms = Math.max(0, props.getGithubRequestDelayMs());
        if (ms == 0) {
            return;
        }
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static String trimMessage(String msg, int maxChars) {
        if (msg == null) {
            return "";
        }
        if (msg.length() <= maxChars) {
            return msg;
        }
        return msg.substring(0, maxChars) + "…";
    }

    private static String escapeMd(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("|", "\\|");
    }
}
