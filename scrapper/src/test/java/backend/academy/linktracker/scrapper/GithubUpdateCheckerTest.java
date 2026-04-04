package backend.academy.linktracker.scrapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.dto.UpdateDetail;
import backend.academy.linktracker.scrapper.updateChecker.GithubUpdateChecker;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;

@ExtendWith(MockitoExtension.class)
class GithubUpdateCheckerTest {

    @Mock
    private RestClient githubRestClient;

    private GithubUpdateChecker checker;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @BeforeEach
    void setUp() {
        checker = new GithubUpdateChecker(githubRestClient, objectMapper);
    }

    @Test
    void supportsGithubLinks() {
        assertTrue(checker.supports("https://github.com/user/repo"));
        assertFalse(checker.supports("https://stackoverflow.com/q/1"));
    }

    @Test
    void shouldReturnUpdateDetailWhenNewEventsExist() {
        OffsetDateTime lastCheck = OffsetDateTime.now().minusDays(1);
        Link link = new Link(1L, "https://github.com/owner/repo", lastCheck, lastCheck, lastCheck, List.of());

        String now = OffsetDateTime.now().toString();
        String jsonResponse = """
            [
              {
                "created_at": "%s",
                "type": "PushEvent",
                "actor": { "login": "test-user" },
                "payload": {
                  "commits": [{"message": "Fix all bugs"}]
                }
              }
            ]
            """.formatted(now);

        var uriSpec = mock(RestClient.RequestHeadersUriSpec.class);
        var headersSpec = mock(RestClient.RequestHeadersSpec.class);
        var responseSpec = mock(RestClient.ResponseSpec.class);

        when(githubRestClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString(), any(), any())).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn(jsonResponse);

        Optional<UpdateDetail> result = checker.checkUpdates(link);

        assertTrue(result.isPresent());
        UpdateDetail detail = result.get();
        assertEquals("test-user", detail.author());
        assertTrue(detail.title().contains("Fix all bugs"));
        assertEquals("PushEvent", detail.eventType());
    }

    @Test
    void shouldReturnEmptyWhenNoNewEvents() {
        OffsetDateTime now = OffsetDateTime.now();
        Link link = new Link(1L, "https://github.com/owner/repo", now, now, now, List.of());

        String jsonResponse = "[{\"created_at\":\"" + now
                + "\", \"type\":\"PushEvent\", \"actor\":{\"login\":\"u\"}, \"payload\":{}}]";

        var uriSpec = mock(RestClient.RequestHeadersUriSpec.class);
        var headersSpec = mock(RestClient.RequestHeadersSpec.class);
        var responseSpec = mock(RestClient.ResponseSpec.class);

        when(githubRestClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString(), any(), any())).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn(jsonResponse);

        Optional<UpdateDetail> result = checker.checkUpdates(link);

        assertTrue(result.isEmpty());
    }
}
