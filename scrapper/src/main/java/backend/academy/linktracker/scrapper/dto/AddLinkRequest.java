package backend.academy.linktracker.scrapper.dto;

import java.util.List;

public record AddLinkRequest(long chatId, String url, List<String> tags) {}
