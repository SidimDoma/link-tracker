package backend.academy.linktracker.bot.dto;

public record LinkUpdate(Long id, String url, UpdateDetail detail, Long chatId) {}
