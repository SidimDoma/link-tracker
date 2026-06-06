package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.dto.CommandResponse;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UnknownCommand implements Command {

    private final TelegramBot bot;

    @Override
    public String name() {
        return "__unknown__";
    }

    @Override
    public String description() {
        return "__unknown__";
    }

    @Override
    public CommandResponse handle(Update update) {

        return new CommandResponse("Неизвестная команда. Используйте /help, чтобы посмотреть доступные команды.");
    }
}
