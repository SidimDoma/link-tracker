package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.dto.CommandResponse;
import backend.academy.linktracker.bot.service.StateService;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(5)
@RequiredArgsConstructor
public class CancelCommand implements Command {

    private final TelegramBot bot;
    private final StateService stateService;

    @Override
    public String name() {
        return "/cancel";
    }

    @Override
    public String description() {
        return "Отменить действие";
    }

    @Override
    public CommandResponse handle(Update update) {
        var chatId = update.message().chat().id();

        stateService.clearState(chatId);

        return new CommandResponse("Операция отменена.");
    }
}
