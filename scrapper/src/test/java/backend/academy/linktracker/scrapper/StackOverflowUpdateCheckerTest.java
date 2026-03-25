package backend.academy.linktracker.scrapper;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.dto.StackOverflowResponse;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import backend.academy.linktracker.scrapper.updateChecker.StackOverflowUpdateChecker;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;

@ExtendWith(MockitoExtension.class)
class StackOverflowUpdateCheckerTest {

    @Mock
    private RestClient client;

    @Mock
    private StackoverflowProperties props;

    @InjectMocks
    private StackOverflowUpdateChecker checker;

    @Test
    void supportsStackOverflowLinks() {
        assertTrue(checker.supports("https://stackoverflow.com/questions/123"));
    }

    @Test
    void shouldReturnFalseIfNoItems() {

        StackOverflowResponse response = new StackOverflowResponse(List.of());

        RestClient.RequestHeadersUriSpec uriSpec = mock(RestClient.RequestHeadersUriSpec.class);
        RestClient.RequestHeadersSpec headersSpec = mock(RestClient.RequestHeadersSpec.class);
        RestClient.ResponseSpec responseSpec = mock(RestClient.ResponseSpec.class);

        when(client.get()).thenReturn(uriSpec);
        when(uriSpec.uri(any(Function.class))).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(StackOverflowResponse.class)).thenReturn(response);

        Link link = new Link(
                1L,
                "https://stackoverflow.com/questions/123/test",
                OffsetDateTime.now(),
                OffsetDateTime.now(),
                OffsetDateTime.now(),
                List.of());

        assertFalse(checker.hasUpdates(link));
    }
}
