package backend.academy.linktracker.scrapper.domain;

import java.time.OffsetDateTime;
import java.util.List;

public record Link(
        Long id,
        String url,
        OffsetDateTime lastCheckTime,
        OffsetDateTime lastUpdateTime,
        OffsetDateTime createdAt,
        List<String> tags) {}
