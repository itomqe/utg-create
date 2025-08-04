package com.snc.glide.test;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import org.kohsuke.github.GHPullRequest;
import org.kohsuke.github.GHPullRequestFileDetail;
import org.kohsuke.github.GHRepository;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Logger;

public class PRAnalyzer {

    private static final Logger LOGGER = Logger.getLogger(PRAnalyzer.class.getName());
    private static final String GITHUB_TOKEN = "dummytoken"; // Replace with your token
    private static final String REPO_OWNER = "dummyusername";
    private static final String REPO_NAME = "internet-banking-concept-microservices";

    private GitHubConnector connector;

    public PRAnalyzer() {
        this.connector = new GitHubConnector(GITHUB_TOKEN);
    }

//    public static void main(String[] args) throws IOException {
//        PRAnalyzer analyzer = new PRAnalyzer();
//
//        // Test GitHub connection
//        if (analyzer.testGitHubConnection()) {
//            int prNumber = 123; // Example PR number
//            analyzer.analyzePullRequest(prNumber);
//        } else {
//            System.err.println("Failed to connect to GitHub. Please check your token and internet connection.");
//        }
//    }

    /**
     * Test GitHub connection and display connection information
     * @return true if connection successful, false otherwise
     */
    public boolean testGitHubConnection() {
        if (!connector.connect()) {
            System.err.println("❌ Failed to connect to GitHub");
            return false;
        }

        GitHubConnector.ConnectionStatus status = connector.testConnection();
        if (status.isConnected()) {
            System.out.println("✅ Successfully connected to GitHub!");
            GitHubConnector.ConnectionDetails details = status.getDetails();
            if (details != null) {
                System.out.println("   User: " + details.getUsername() + 
                                 " (" + details.getDisplayName() + ")");
                System.out.println("   API Rate Limit: " + details.getApiRateRemaining() + 
                                 "/" + details.getApiRateLimit());
            }
            return true;
        } else {
            System.err.println("❌ GitHub connection test failed: " + status.getMessage());
            return false;
        }
    }

    public void analyzePullRequest(int prNumber) throws IOException {
        GHRepository repo = connector.getRepository(REPO_OWNER, REPO_NAME);
        if (repo == null) {
            LOGGER.severe("Failed to get repository: " + REPO_OWNER + "/" + REPO_NAME);
            return;
        }

        GHPullRequest pr = connector.getPullRequest(repo, prNumber);
        if (pr == null) {
            LOGGER.severe("Failed to get PR #" + prNumber);
            return;
        }

        List<GHPullRequestFileDetail> files = pr.listFiles().toList();
        System.out.println("Changed Files in PR #" + prNumber + ":");

        for (GHPullRequestFileDetail file : files) {
            if (file.getFilename().endsWith(".java")) {
                System.out.println("🔍 Analyzing: " + file.getFilename());
                String rawUrl = file.getRawUrl().toString();
                analyzeJavaFile(rawUrl);
            }
        }
    }

    private void analyzeJavaFile(String rawUrl) {
        try (Scanner scanner = new Scanner(new URL(rawUrl).openStream()).useDelimiter("\\A")) {
            String fileContent = scanner.hasNext() ? scanner.next() : "";

            JavaParser parser = new JavaParser();
            ParseResult<CompilationUnit> result = parser.parse(fileContent);

            if (result.isSuccessful() && result.getResult().isPresent()) {
                CompilationUnit cu = result.getResult().get();

                cu.findAll(MethodDeclaration.class).forEach(method -> {
                    String methodName = method.getNameAsString();
                    System.out.println("💡 Suggest test case: test_" + methodName + "()");
                });
            } else {
                System.err.println("Failed to parse Java file: " + rawUrl);
            }
        } catch (Exception e) {
            System.err.println("Failed to analyze file: " + e.getMessage());
        }
    }
}
