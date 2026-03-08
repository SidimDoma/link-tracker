package backend.academy.linktracker.scrapper.updateChecker;

import backend.academy.linktracker.scrapper.dto.GitHubResponse;
import backend.academy.linktracker.scrapper.service.TrackedLink;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class GithubUpdateChecker implements UpdateChecker {

    private final RestClient githubRestClient;

    @Override
    public boolean supports(String url) {
        return url.contains("github.com");
    }

    @Override
    public boolean hasUpdates(TrackedLink link) {
        try {
            String[] parts = link.getUrl().split("/");
            String owner = parts[3];
            String repo = parts[4];

            GitHubResponse response = githubRestClient
                    .get()
                    .uri("/repos/{owner}/{repo}", owner, repo)
                    .retrieve()
                    .body(GitHubResponse.class);

            if (response == null) {
                return false;
            }

            return response.updatedAt().isAfter(link.getLastChecked());

        } catch (Exception e) {
            return false;
        }
    }
}
