package backend.academy.linktracker.scrapper.updateChecker;

import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.dto.UpdateDetail;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class GithubUpdateChecker implements UpdateChecker {
    private final RestClient githubRestClient;
    private final ObjectMapper objectMapper;

    @Override
    public boolean supports(String url) {
        return url.contains("github.com");
    }

    @Override
    public Optional<UpdateDetail> checkUpdates(Link link) {
        try {
            String path = link.url().replace("https://github.com/", "").replaceAll("/$", "");

            String[] parts = path.split("/");
            if (parts.length < 2) return Optional.empty();

            String owner = parts[0];
            String repo = parts[1];

            log.info("--- Checking GitHub: {}/{} ---", owner, repo);

            String responseBody = githubRestClient
                    .get()
                    .uri("/repos/{owner}/{repo}/events?per_page=1", owner, repo)
                    .retrieve()
                    .body(String.class);

            if (responseBody == null || responseBody.isBlank()) {
                return Optional.empty();
            }

            JsonNode root = objectMapper.readTree(responseBody);

            if (!root.isArray() || root.isEmpty()) {
                log.info("--- End: No events found ---");
                return Optional.empty();
            }

            JsonNode event = root.get(0);
            OffsetDateTime createdAt =
                    OffsetDateTime.parse(event.get("created_at").asText());

            if (link.lastUpdateTime() != null && !createdAt.isAfter(link.lastUpdateTime())) {
                log.info("--- End: No new events ---");
                return Optional.empty();
            }

            String type = event.get("type").asText();
            String author = event.path("actor").path("login").asText("unknown");

            JsonNode payload = event.get("payload");
            String title = extractTitle(payload, type);
            String body = extractBody(payload);

            log.info("--- End: Found new update! ---");

            return Optional.of(new UpdateDetail(
                    author, title, body.length() > 200 ? body.substring(0, 197) + "..." : body, createdAt, type));

        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("404")) {
                log.warn("--- End: Repo not found (404) ---");
            } else {
                log.error("--- End: Error checking GitHub: {} ---", e.getMessage());
            }
            return Optional.empty();
        }
    }

    private String extractTitle(JsonNode payload, String type) {
        log.info("Payload content: {}", payload.toString()); // Глянь в консоль, что там внутри!

        if (payload.has("issue")) return payload.path("issue").path("title").asText();
        if (payload.has("pull_request"))
            return payload.path("pull_request").path("title").asText();

        JsonNode commits = payload.path("commits");
        if (commits.isArray() && !commits.isEmpty()) {
            return "Commit: " + commits.get(0).path("message").asText();
        }

        return "Activity: " + type;
    }

    private String extractBody(JsonNode payload) {
        if (payload.has("issue")) return payload.path("issue").path("body").asText("");
        if (payload.has("pull_request"))
            return payload.path("pull_request").path("body").asText("");

        JsonNode commits = payload.path("commits");
        if (commits.isArray() && !commits.isEmpty()) {
            return commits.get(0).path("message").asText("");
        }

        return "No description provided";
    }
}
