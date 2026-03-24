package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.dto.CommandResponse;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
@RequiredArgsConstructor
public class HelpCommand implements Command {

    private final TelegramBot bot;

    @Override
    public String name() {
        return "/help";
    }

    @Override
    public String description() {
        return "Показать список команд";
    }

    @Override
    public CommandResponse handle(Update update) {

        return new CommandResponse("""
                Вот список доступных команд:
                /help
                /track начать отслеживание ссылки
                /untrack прекратить отслеживание ссылки
                /list список отслеживаемых ссылок
                /cancel отменить действие
                /start перезапуск бота (с остановкой текущих операций)
                """);
    }
}
