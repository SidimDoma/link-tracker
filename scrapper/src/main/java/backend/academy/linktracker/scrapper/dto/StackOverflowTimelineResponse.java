package backend.academy.linktracker.scrapper.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record StackOverflowTimelineResponse(List<TimelineItem> items) {
    public record TimelineItem(
            @JsonProperty("timeline_type") String timelineType,
            @JsonProperty("display_name") String userDisplayName,
            @JsonProperty("creation_date") long creationDate,
            @JsonProperty("body") String body) {}
}
