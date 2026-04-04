package backend.academy.linktracker.scrapper.dto;

public record LinkUpdate(Long id, String url, UpdateDetail detail, Object chatId) {}
