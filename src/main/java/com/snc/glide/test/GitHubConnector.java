package com.snc.glide.test;

import org.kohsuke.github.*;
import java.io.IOException;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * GitHub API connector with enhanced error handling and configuration management
 */
public class GitHubConnector {

    private static final Logger LOGGER = Logger.getLogger(GitHubConnector.class.getName());

    private GitHub github;
    private String token;
    private boolean isConnected;

    /**
     * Constructor with OAuth token
     * @param token GitHub Personal Access Token
     */
    public GitHubConnector(String token) {
        this.token = token;
        this.isConnected = false;
    }

    /**
     * Establish connection to GitHub API
     * @return true if connection successful, false otherwise
     */
    public boolean connect() {
        try {
            if (token == null || token.trim().isEmpty()) {
                LOGGER.severe("GitHub token is null or empty");
                return false;
            }

            // Create GitHub instance with OAuth token
            this.github = new GitHubBuilder()
                    .withOAuthToken(token)
                    .build();

            // Test connection by getting current user
            GHUser user = github.getMyself();
            LOGGER.info("Successfully connected to GitHub as: " + user.getLogin());

            this.isConnected = true;
            return true;

        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to connect to GitHub: " + e.getMessage(), e);
            this.isConnected = false;
            return false;
        }
    }

    /**
     * Test GitHub API connectivity and token validity
     * @return ConnectionStatus object with details
     */
    public ConnectionStatus testConnection() {
        try {
            if (github == null) {
                return new ConnectionStatus(false, "Not connected. Call connect() first.", null);
            }

            GHUser user = github.getMyself();
            GHRateLimit rateLimit = github.getRateLimit();

            return new ConnectionStatus(true,
                "Connected successfully",
                new ConnectionDetails(
                    user.getLogin(),
                    user.getName(),
                    rateLimit.getRemaining(),
                    rateLimit.getLimit()
                ));

        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Connection test failed: " + e.getMessage(), e);
            return new ConnectionStatus(false, "Connection test failed: " + e.getMessage(), null);
        }
    }

    /**
     * Get repository by owner and name
     * @param owner Repository owner
     * @param repoName Repository name
     * @return GHRepository object or null if not found
     */
    public GHRepository getRepository(String owner, String repoName) {
        if (!isConnected || github == null) {
            LOGGER.warning("Not connected to GitHub. Call connect() first.");
            return null;
        }

        try {
            String fullName = owner + "/" + repoName;
            GHRepository repo = github.getRepository(fullName);
            LOGGER.info("Successfully retrieved repository: " + fullName);
            return repo;

        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to get repository " + owner + "/" + repoName + ": " + e.getMessage(), e);
            return null;
        }
    }

    /**
     * Get pull request by number
     * @param repository GHRepository object
     * @param prNumber Pull request number
     * @return GHPullRequest object or null if not found
     */
    public GHPullRequest getPullRequest(GHRepository repository, int prNumber) {
        if (repository == null) {
            LOGGER.warning("Repository is null");
            return null;
        }

        try {
            GHPullRequest pr = repository.getPullRequest(prNumber);
            LOGGER.info("Successfully retrieved PR #" + prNumber + " from " + repository.getFullName());
            return pr;

        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to get PR #" + prNumber + ": " + e.getMessage(), e);
            return null;
        }
    }

    /**
     * Check if connected to GitHub
     * @return true if connected, false otherwise
     */
    public boolean isConnected() {
        return isConnected && github != null;
    }

    /**
     * Get GitHub API instance
     * @return GitHub instance or null if not connected
     */
    public GitHub getGitHub() {
        return github;
    }

    /**
     * Disconnect from GitHub (cleanup)
     */
    public void disconnect() {
        this.github = null;
        this.isConnected = false;
        LOGGER.info("Disconnected from GitHub");
    }

    /**
     * Connection status information
     */
    public static class ConnectionStatus {
        private final boolean connected;
        private final String message;
        private final ConnectionDetails details;

        public ConnectionStatus(boolean connected, String message, ConnectionDetails details) {
            this.connected = connected;
            this.message = message;
            this.details = details;
        }

        public boolean isConnected() { return connected; }
        public String getMessage() { return message; }
        public ConnectionDetails getDetails() { return details; }

        @Override
        public String toString() {
            return "ConnectionStatus{connected=" + connected + ", message='" + message + "', details=" + details + "}";
        }
    }

    /**
     * Detailed connection information
     */
    public static class ConnectionDetails {
        private final String username;
        private final String displayName;
        private final int apiRateRemaining;
        private final int apiRateLimit;

        public ConnectionDetails(String username, String displayName, int apiRateRemaining, int apiRateLimit) {
            this.username = username;
            this.displayName = displayName;
            this.apiRateRemaining = apiRateRemaining;
            this.apiRateLimit = apiRateLimit;
        }

        public String getUsername() { return username; }
        public String getDisplayName() { return displayName; }
        public int getApiRateRemaining() { return apiRateRemaining; }
        public int getApiRateLimit() { return apiRateLimit; }

        @Override
        public String toString() {
            return "ConnectionDetails{" +
                   "username='" + username + '\'' +
                   ", displayName='" + displayName + '\'' +
                   ", apiRateRemaining=" + apiRateRemaining +
                   ", apiRateLimit=" + apiRateLimit +
                   '}';
        }
    }
}
