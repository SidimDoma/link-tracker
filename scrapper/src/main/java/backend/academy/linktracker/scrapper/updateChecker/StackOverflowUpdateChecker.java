package backend.academy.linktracker.scrapper.updateChecker;

import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.dto.UpdateDetail;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.StreamSupport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class StackOverflowUpdateChecker implements UpdateChecker {
    private final RestClient stackoverflowRestClient;
    private final ObjectMapper objectMapper;

    private static final Pattern SO_PATTERN = Pattern.compile("questions/(\\d+)");

    @Override
    public boolean supports(String url) {
        return url != null && url.contains("stackoverflow.com/questions/");
    }

    @Override
    public Optional<UpdateDetail> checkUpdates(Link link) {
        String questionId = extractQuestionId(link.url());
        if (questionId == null) return Optional.empty();

        try {
            String questionInfoResponse = stackoverflowRestClient
                    .get()
                    .uri("/questions/{id}?site=stackoverflow", questionId)
                    .retrieve()
                    .body(String.class);

            JsonNode questionRoot = objectMapper.readTree(questionInfoResponse);
            JsonNode questionItem = questionRoot.path("items").get(0);
            if (questionItem == null) return Optional.empty();

            String questionTitle = questionItem.path("title").asText("Вопрос на StackOverflow");

            String responseBody = stackoverflowRestClient
                    .get()
                    .uri("/questions/{id}/timeline?site=stackoverflow&filter=withbody", questionId)
                    .retrieve()
                    .body(String.class);

            if (responseBody == null || responseBody.isBlank()) return Optional.empty();

            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode items = root.path("items");

            if (!items.isArray() || items.isEmpty()) return Optional.empty();

            JsonNode latestItem = StreamSupport.stream(items.spliterator(), false)
                    .filter(this::isRelevantEvent)
                    .max(Comparator.comparingLong(
                            item -> item.path("creation_date").asLong(0)))
                    .orElse(null);

            if (latestItem == null) return Optional.empty();

            long epochSecond = latestItem.path("creation_date").asLong();
            OffsetDateTime createdAt = OffsetDateTime.ofInstant(Instant.ofEpochSecond(epochSecond), ZoneOffset.UTC);

            if (link.lastUpdateTime() != null && !createdAt.isAfter(link.lastUpdateTime())) {
                return Optional.empty();
            }

            String type = latestItem.path("timeline_type").asText("unknown");

            String author = latestItem
                    .path("user")
                    .path("display_name")
                    .asText(latestItem.path("owner").path("display_name").asText("Anonymous"));

            String body = latestItem.path("body").asText("");
            if (body.isBlank()) {
                body = latestItem.path("comment").asText("Описание отсутствует");
            }

            return Optional.of(new UpdateDetail(author, questionTitle, truncate(body), createdAt, convertType(type)));

        } catch (Exception e) {
            log.error("SO Update check failed for {}: {}", link.url(), e.getMessage());
            return Optional.empty();
        }
    }

    private boolean isRelevantEvent(JsonNode item) {
        String type = item.path("timeline_type").asText("");
        return type.equals("answer") || type.equals("comment");
    }

    private String convertType(String type) {
        return switch (type) {
            case "answer" -> "Новый ответ";
            case "comment" -> "Новый комментарий";
            default -> "Активность: " + type;
        };
    }

    private String truncate(String html) {
        if (html == null) return "";
        String text = html.replaceAll("<[^>]*>", "").trim(); // Убираем HTML-теги
        return text.length() > 200 ? text.substring(0, 197) + "..." : text;
    }

    private String extractQuestionId(String url) {
        if (url == null) return null;
        Matcher matcher = SO_PATTERN.matcher(url);
        return matcher.find() ? matcher.group(1) : null;
    }
}
