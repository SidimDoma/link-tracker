package backend.academy.linktracker.scrapper.updateChecker;

import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.dto.StackOverflowResponse;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class StackOverflowUpdateChecker implements UpdateChecker {

    private final RestClient stackoverflowRestClient;
    private final StackoverflowProperties properties;

    @Override
    public boolean supports(String url) {
        return url.contains("stackoverflow.com");
    }

    @Override
    public boolean hasUpdates(Link link) {
        try {
            String questionId = extractQuestionId(link.url());

            StackOverflowResponse response = stackoverflowRestClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/questions/{id}")
                            .queryParam("site", "stackoverflow")
                            .queryParam("key", properties.getKey())
                            .queryParam("access_token", properties.getAccessToken())
                            .build(questionId))
                    .retrieve()
                    .body(StackOverflowResponse.class);

            if (response == null || response.items() == null || response.items().isEmpty()) {
                return false;
            }

            Instant lastActivity = response.items().getFirst().lastActivityInstant();
            Instant lastChecked = (link.lastCheckTime() != null ? link.lastCheckTime() : link.createdAt()).toInstant();

            return lastActivity.isAfter(lastChecked);
        } catch (Exception e) {
            return false;
        }
    }

    private String extractQuestionId(String url) {
        String[] parts = url.split("/");
        return parts[4];
    }
}
