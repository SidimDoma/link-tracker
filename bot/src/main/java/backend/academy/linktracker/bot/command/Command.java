package backend.academy.linktracker.bot.command;

import com.pengrad.telegrambot.model.Update;

public interface Command {

    String name();

    String description();

    void handle(Update update);
}
