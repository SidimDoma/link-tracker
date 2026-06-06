package backend.academy.linktracker.bot.dto;

import java.time.OffsetDateTime;

public record UpdateDetail(
        String author, String title, String contentPreview, OffsetDateTime createdAt, String eventType) {}
