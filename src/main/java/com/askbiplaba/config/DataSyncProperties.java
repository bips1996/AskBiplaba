package com.askbiplaba.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "datasync")
public class DataSyncProperties {

    private String directory = System.getProperty("user.dir", ".") + "/external-data";
    private String resumeGoogleFileId = "";
    private String githubUsername = "";
    private String portfolioUrl = "";
    private String githubToken = "";

    private int githubReposListPageSize = 60;
    private int githubReposToDetail = 6;
    private int githubCommitsPerRepo = 12;
    private int githubPullsPerRepo = 8;
    private int githubReadmeMaxChars = 6000;
    private int githubPullBodyMaxChars = 600;
    private int githubCommitMessageMaxChars = 120;
    private int githubRequestDelayMs = 120;
    private boolean githubPullsOnlyMerged = true;

    private int portfolioMaxPages = 6;
    private int portfolioRequestDelayMs = 220;

    public String getDirectory() {
        return directory;
    }

    public void setDirectory(String directory) {
        this.directory = directory;
    }

    public String getResumeGoogleFileId() {
        return resumeGoogleFileId;
    }

    public void setResumeGoogleFileId(String resumeGoogleFileId) {
        this.resumeGoogleFileId = resumeGoogleFileId;
    }

    public String getGithubUsername() {
        return githubUsername;
    }

    public void setGithubUsername(String githubUsername) {
        this.githubUsername = githubUsername;
    }

    public String getPortfolioUrl() {
        return portfolioUrl;
    }

    public void setPortfolioUrl(String portfolioUrl) {
        this.portfolioUrl = portfolioUrl;
    }

    public String getGithubToken() {
        return githubToken;
    }

    public void setGithubToken(String githubToken) {
        this.githubToken = githubToken;
    }

    public int getGithubReposListPageSize() {
        return githubReposListPageSize;
    }

    public void setGithubReposListPageSize(int githubReposListPageSize) {
        this.githubReposListPageSize = githubReposListPageSize;
    }

    public int getGithubReposToDetail() {
        return githubReposToDetail;
    }

    public void setGithubReposToDetail(int githubReposToDetail) {
        this.githubReposToDetail = githubReposToDetail;
    }

    public int getGithubCommitsPerRepo() {
        return githubCommitsPerRepo;
    }

    public void setGithubCommitsPerRepo(int githubCommitsPerRepo) {
        this.githubCommitsPerRepo = githubCommitsPerRepo;
    }

    public int getGithubPullsPerRepo() {
        return githubPullsPerRepo;
    }

    public void setGithubPullsPerRepo(int githubPullsPerRepo) {
        this.githubPullsPerRepo = githubPullsPerRepo;
    }

    public int getGithubReadmeMaxChars() {
        return githubReadmeMaxChars;
    }

    public void setGithubReadmeMaxChars(int githubReadmeMaxChars) {
        this.githubReadmeMaxChars = githubReadmeMaxChars;
    }

    public int getGithubPullBodyMaxChars() {
        return githubPullBodyMaxChars;
    }

    public void setGithubPullBodyMaxChars(int githubPullBodyMaxChars) {
        this.githubPullBodyMaxChars = githubPullBodyMaxChars;
    }

    public int getGithubCommitMessageMaxChars() {
        return githubCommitMessageMaxChars;
    }

    public void setGithubCommitMessageMaxChars(int githubCommitMessageMaxChars) {
        this.githubCommitMessageMaxChars = githubCommitMessageMaxChars;
    }

    public int getGithubRequestDelayMs() {
        return githubRequestDelayMs;
    }

    public void setGithubRequestDelayMs(int githubRequestDelayMs) {
        this.githubRequestDelayMs = githubRequestDelayMs;
    }

    public int getPortfolioMaxPages() {
        return portfolioMaxPages;
    }

    public void setPortfolioMaxPages(int portfolioMaxPages) {
        this.portfolioMaxPages = portfolioMaxPages;
    }

    public int getPortfolioRequestDelayMs() {
        return portfolioRequestDelayMs;
    }

    public void setPortfolioRequestDelayMs(int portfolioRequestDelayMs) {
        this.portfolioRequestDelayMs = portfolioRequestDelayMs;
    }

    public boolean isGithubPullsOnlyMerged() {
        return githubPullsOnlyMerged;
    }

    public void setGithubPullsOnlyMerged(boolean githubPullsOnlyMerged) {
        this.githubPullsOnlyMerged = githubPullsOnlyMerged;
    }
}
