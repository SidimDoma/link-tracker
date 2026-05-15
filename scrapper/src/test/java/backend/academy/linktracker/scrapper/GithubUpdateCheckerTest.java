package backend.academy.linktracker.scrapper;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.anyUrl;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.updateChecker.GithubUpdateChecker;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

@WireMockTest(httpPort = 8089)
class GithubUpdateCheckerTest {
    private GithubUpdateChecker checker;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @BeforeEach
    void setUp() {
        RestClient restClient =
                RestClient.builder().baseUrl("http://localhost:8089").build();
        checker = new GithubUpdateChecker(restClient, objectMapper);
    }

    @Test
    void shouldReturnUpdateDetailForIssueEvent() {
        String owner = "owner";
        String repo = "repo";
        Link link = new Link(
                1L,
                "https://github.com/" + owner + "/" + repo,
                OffsetDateTime.now().minusDays(1),
                null,
                null,
                List.of());

        stubFor(get(urlEqualTo("/repos/" + owner + "/" + repo + "/events?per_page=1"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                    [
                      {
                        "type": "IssuesEvent",
                        "created_at": "%s",
                        "actor": { "login": "issue-closer" },
                        "payload": {
                          "action": "opened",
                          "issue": { "title": "Critical bug in production", "body": "It just doesn't work!" }
                        }
                      }
                    ]
                    """.formatted(OffsetDateTime.now().toString()))));

        var result = checker.checkUpdates(link);

        assertTrue(result.isPresent());
        assertEquals("issue-closer", result.get().author());
        assertTrue(result.get().title().contains("Critical bug"));
    }

    @Test
    void shouldTruncateLongBodyTo200Characters() {
        OffsetDateTime past = OffsetDateTime.now().minusDays(1);
        String longBody = "A".repeat(300);
        String json = """
        [ { "type": "PushEvent", "created_at": "%s", "actor": {"login":"u"},
            "payload": { "commits": [{"message": "%s"}] } } ]
        """.formatted(OffsetDateTime.now(), longBody);

        stubFor(get(anyUrl()).willReturn(okJson(json)));

        var result = checker.checkUpdates(new Link(1L, "https://github.com/owner/repo", past, past, past, List.of()));

        assertThat(result).isPresent();
        assertThat(result.get().contentPreview()).hasSize(200);
        assertThat(result.get().contentPreview()).endsWith("...");
    }

    @Test
    void shouldDetectGitHubPullRequest() {
        OffsetDateTime past = OffsetDateTime.now().minusDays(1);
        Link link = new Link(1L, "https://github.com/owner/repo", past, past, past, List.of());

        stubFor(get(anyUrl()).willReturn(okJson("""
    [
      {
        "type": "PullRequestEvent",
        "created_at": "%s",
        "actor": { "login": "coder" },
        "payload": {
          "action": "opened",
          "pull_request": { "title": "Add Kafka support" }
        }
      }
    ]
    """.formatted(OffsetDateTime.now()))));

        var result = checker.checkUpdates(link);

        assertThat(result).isPresent();
        assertThat(result.get().author()).isEqualTo("coder");
    }

    @Test
    @DisplayName("Should return empty and log error on 403 Forbidden")
    void shouldReturnEmptyOnApiError() {
        stubFor(get(anyUrl())
                .willReturn(aResponse().withStatus(403).withBody("{\"message\": \"API rate limit exceeded\"}")));

        OffsetDateTime lastCheck = OffsetDateTime.now().minusDays(1);
        Link link = new Link(1L, "...", lastCheck, lastCheck, lastCheck, List.of());

        var result = checker.checkUpdates(link);

        assertTrue(result.isEmpty());
    }
}
