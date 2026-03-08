package backend.academy.linktracker.bot.command;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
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
    public void handle(Update update) {
        var chatId = update.message().chat().id();

        bot.execute(new SendMessage(chatId, """
                Вот список доступных команд:
                /help
                /track начать отслеживание ссылки
                /untrack прекратить отслеживание ссылки
                /list список отслеживаемых ссылок
                /cancel отменить действие
                /start перезапуск бота (с остановкой текущих операций)
                """));
    }
}
