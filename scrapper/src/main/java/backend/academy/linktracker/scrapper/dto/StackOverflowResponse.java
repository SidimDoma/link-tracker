package backend.academy.linktracker.scrapper.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;

public record StackOverflowResponse(List<QuestionItem> items) {
    public record QuestionItem(
            @JsonProperty("question_id") long questionId,
            @JsonProperty("last_activity_date") long lastActivityDate) {
        public Instant lastActivityInstant() {
            return Instant.ofEpochSecond(lastActivityDate);
        }
    }
}
