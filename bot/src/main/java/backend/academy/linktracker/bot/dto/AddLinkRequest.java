package backend.academy.linktracker.bot.dto;

import java.util.List;

public record AddLinkRequest(Long chatId, String url, List<String> tags) {}
