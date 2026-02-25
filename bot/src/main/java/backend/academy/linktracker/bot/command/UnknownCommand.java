package backend.academy.linktracker.bot.command;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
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
    public void handle(Update update) {
        var chatId = update.message().chat().id();

        bot.execute(
                new SendMessage(chatId, "Неизвестная команда. Используйте /help, чтобы посмотреть доступные команды."));
    }
}
