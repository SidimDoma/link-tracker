package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.service.StateService;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(6)
@RequiredArgsConstructor
public class StartCommand implements Command {

    private final TelegramBot bot;
    private final StateService stateService;
    private final ScrapperClient scrapperClient;

    @Override
    public String name() {
        return "/start";
    }

    @Override
    public String description() {
        return "Перезапустить бота";
    }

    @Override
    public void handle(Update update) {
        var chatId = update.message().chat().id();

        stateService.clearState(chatId);

        try {
            scrapperClient.registerChat(chatId);
        } catch (Exception ignored) {
        }

        bot.execute(
                new SendMessage(chatId, "Добро пожаловать! Используйте /help, чтобы посмотреть доступные команды."));
    }
}
