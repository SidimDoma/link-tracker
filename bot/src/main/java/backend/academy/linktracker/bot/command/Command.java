package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.dto.CommandResponse;
import com.pengrad.telegrambot.model.Update;

public interface Command {
    String name();

    String description();

    CommandResponse handle(Update update);
}
