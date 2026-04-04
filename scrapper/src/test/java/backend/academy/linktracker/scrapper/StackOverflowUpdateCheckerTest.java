package backend.academy.linktracker.scrapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.dto.UpdateDetail;
import backend.academy.linktracker.scrapper.updateChecker.StackOverflowUpdateChecker;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;

@ExtendWith(MockitoExtension.class)
class StackOverflowUpdateCheckerTest {

    @Mock
    private RestClient stackOverflowRestClient;

    private StackOverflowUpdateChecker checker;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @BeforeEach
    void setUp() {
        checker = new StackOverflowUpdateChecker(stackOverflowRestClient, objectMapper);
    }

    @Test
    void supportsStackOverflowLinks() {
        assertTrue(checker.supports("https://stackoverflow.com/questions/123"));
        assertFalse(checker.supports("https://github.com/user/repo"));
    }

    @Test
    void shouldReturnUpdateDetailWhenNewActivityExists() {
        String url = "https://stackoverflow.com/questions/12345";
        OffsetDateTime lastCheck = OffsetDateTime.now().minusDays(1);
        Link link = new Link(1L, url, lastCheck, lastCheck, lastCheck, List.of());

        long futureTime = OffsetDateTime.now().plusHours(1).toEpochSecond();
        String jsonResponse = """
        {
          "items": [
            {
              "creation_date": %d,
              "timeline_type": "answer",
              "user": { "display_name": "Skeet" },
              "body": "Just use a monad"
            }
          ]
        }
        """.formatted(futureTime);

        var uriSpec = mock(RestClient.RequestHeadersUriSpec.class);
        var headersSpec = mock(RestClient.RequestHeadersSpec.class);
        var responseSpec = mock(RestClient.ResponseSpec.class);

        when(stackOverflowRestClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString(), any(Object[].class))).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn(jsonResponse);

        Optional<UpdateDetail> result = checker.checkUpdates(link);

        assertTrue(result.isPresent(), "Checker should find the update");
        assertEquals("Skeet", result.get().author());
    }

    @Test
    void shouldReturnEmptyWhenNoItemsInResponse() {
        Link link = new Link(1L, "https://stackoverflow.com/questions/123", null, null, null, List.of());
        String emptyResponse = "{ \"items\": [] }";

        var uriSpec = mock(RestClient.RequestHeadersUriSpec.class);
        var headersSpec = mock(RestClient.RequestHeadersSpec.class);
        var responseSpec = mock(RestClient.ResponseSpec.class);

        when(stackOverflowRestClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(any(Function.class))).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn(emptyResponse);

        Optional<UpdateDetail> result = checker.checkUpdates(link);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyWhenActivityIsOld() {
        OffsetDateTime lastActivity = OffsetDateTime.now().minusWeeks(1);
        OffsetDateTime lastCheck = OffsetDateTime.now().minusDays(1);
        Link link = new Link(1L, "https://stackoverflow.com/questions/123", lastCheck, lastCheck, lastCheck, List.of());

        String jsonResponse = """
            {
              "items": [{ "last_activity_date": %d, "owner": {"display_name":"u"}, "title":"t" }]
            }
            """.formatted(lastActivity.toEpochSecond());

        var uriSpec = mock(RestClient.RequestHeadersUriSpec.class);
        var headersSpec = mock(RestClient.RequestHeadersSpec.class);
        var responseSpec = mock(RestClient.ResponseSpec.class);

        when(stackOverflowRestClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(any(Function.class))).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn(jsonResponse);

        Optional<UpdateDetail> result = checker.checkUpdates(link);

        assertTrue(result.isEmpty());
    }
}
