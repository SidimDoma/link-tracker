package backend.academy.linktracker.bot.dto;

public record RemoveLinkRequest(long chatId, String url) {}
