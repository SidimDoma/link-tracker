package backend.academy.linktracker.bot.dto;

import java.util.List;

public record TrackedLinkResponse(String url, List<String> tags) {

    public TrackedLinkResponse {
        if (tags == null) {
            tags = List.of();
        }
    }
}
