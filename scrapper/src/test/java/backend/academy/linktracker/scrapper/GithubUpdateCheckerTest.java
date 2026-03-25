package backend.academy.linktracker.scrapper;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.dto.GitHubResponse;
import backend.academy.linktracker.scrapper.updateChecker.GithubUpdateChecker;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;

@ExtendWith(MockitoExtension.class)
class GithubUpdateCheckerTest {

    @Mock
    private RestClient githubRestClient; // Имя должно СТРОГО совпадать с полем в GithubUpdateChecker

    @InjectMocks
    private GithubUpdateChecker checker;

    @Test
    void supportsGithubLinks() {
        assertTrue(checker.supports("https://github.com/user/repo"));
    }

    @Test
    void shouldReturnTrueWhenRemoteIsAfterLastCheck() {
        OffsetDateTime lastCheck = OffsetDateTime.now().minusDays(1);
        Link link = new Link(1L, "https://github.com/owner/repo", lastCheck, lastCheck, lastCheck, List.of());

        GitHubResponse mockResponse = new GitHubResponse(OffsetDateTime.now().toInstant());

        var uriSpec = mock(RestClient.RequestHeadersUriSpec.class);
        var headersSpec = mock(RestClient.RequestHeadersSpec.class);
        var responseSpec = mock(RestClient.ResponseSpec.class);

        when(githubRestClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString(), any(), any())).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(GitHubResponse.class)).thenReturn(mockResponse);

        assertTrue(checker.hasUpdates(link));
    }

    @Test
    void shouldReturnFalseWhenNoNewUpdates() {
        OffsetDateTime now = OffsetDateTime.now();
        Link link = new Link(1L, "https://github.com/owner/repo", now, now, now, List.of());

        GitHubResponse mockResponse = new GitHubResponse(now.toInstant());

        var uriSpec = mock(RestClient.RequestHeadersUriSpec.class);
        var headersSpec = mock(RestClient.RequestHeadersSpec.class);
        var responseSpec = mock(RestClient.ResponseSpec.class);

        when(githubRestClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString(), any(), any())).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(GitHubResponse.class)).thenReturn(mockResponse);

        assertFalse(checker.hasUpdates(link));
    }
}
