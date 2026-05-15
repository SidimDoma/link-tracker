package backend.academy.linktracker.scrapper;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.dto.UpdateDetail;
import backend.academy.linktracker.scrapper.updateChecker.StackOverflowUpdateChecker;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

@WireMockTest(httpPort = 8089)
class StackOverflowUpdateCheckerTest {
    private StackOverflowUpdateChecker checker;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @BeforeEach
    void setUp() {
        RestClient restClient =
                RestClient.builder().baseUrl("http://localhost:8089").build();
        checker = new StackOverflowUpdateChecker(restClient, objectMapper);
    }

    @Test
    void shouldReturnFullUpdateDetailWithTitleAndBody() {
        String questionId = "12345";
        String url = "https://stackoverflow.com/questions/" + questionId;
        Link link = new Link(1L, url, OffsetDateTime.now().minusDays(1), null, null, List.of());

        stubFor(get(urlPathEqualTo("/questions/" + questionId)).willReturn(okJson("""
                {
                  "items": [{ "title": "How to use WireMock with Spring?" }]
                }
                """)));

        stubFor(get(urlPathEqualTo("/questions/" + questionId + "/timeline")).willReturn(okJson("""
                {
                  "items": [
                    {
                      "timeline_type": "comment",
                      "creation_date": %d,
                      "user": { "display_name": "JavaExpert" },
                      "body": "This is a very helpful comment about testing."
                    }
                  ]
                }
                """.formatted(
                        OffsetDateTime.now().plusMinutes(10).toEpochSecond()))));

        var result = checker.checkUpdates(link);

        assertTrue(result.isPresent());
        UpdateDetail detail = result.get();
        assertEquals("How to use WireMock with Spring?", detail.title());
        assertEquals("JavaExpert", detail.author());
        assertTrue(detail.contentPreview().contains("helpful comment"));
    }
}
