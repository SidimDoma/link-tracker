package backend.academy.linktracker.bot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LinkUpdate(@NotNull Long chatId, @NotBlank String url) {}
