import java.io.IOException;

import com.snc.glide.test.GitHubConnector;
import com.snc.glide.test.PRAnalyzer;

public class AnalyzePR {



	public static void main(String[] args) throws IOException {
        String token = "dummytoken";
		GitHubConnector connector = new GitHubConnector(token); //connect
		connector.connect();
		
		// Pass the connected connector to PRAnalyzer
		PRAnalyzer analyzer = new PRAnalyzer();
//		analyzer.analyzePullRequest(1);

		 //Test GitHub connection
        if (analyzer.testGitHubConnection()) {
            int prNumber = 1; // Example PR number
            analyzer.analyzePullRequest(prNumber);
        } else {
            System.err.println("Failed to connect to GitHub. Please check your token and internet connection.");
        }

	}
}
