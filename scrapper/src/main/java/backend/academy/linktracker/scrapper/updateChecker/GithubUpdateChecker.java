package backend.academy.linktracker.scrapper.updateChecker;

import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.dto.GitHubResponse;
import java.net.URI;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class GithubUpdateChecker implements UpdateChecker {

    private final RestClient githubRestClient;

    @Override
    public boolean supports(String url) {
        return url.contains("github.com");
    }

    @Override
    public boolean hasUpdates(Link link) {
        try {
            URI uri = URI.create(link.url());
            String[] parts = uri.getPath().split("/");
            if (parts.length < 3) return false;

            String owner = parts[1];
            String repo = parts[2];

            GitHubResponse response = githubRestClient
                    .get()
                    .uri("/repos/{owner}/{repo}", owner, repo)
                    .retrieve()
                    .body(GitHubResponse.class);

            if (response == null || response.updatedAt() == null) {
                return false;
            }

            Instant remoteUpdate = response.updatedAt().truncatedTo(ChronoUnit.SECONDS);
            Instant lastChecked = (link.lastCheckTime() != null ? link.lastCheckTime() : link.createdAt())
                    .toInstant()
                    .truncatedTo(ChronoUnit.SECONDS);

            return remoteUpdate.isAfter(lastChecked);
        } catch (Exception e) {
            log.error("Failed to check updates for GitHub link: {}", link.url(), e);
            return false;
        }
    }
}
