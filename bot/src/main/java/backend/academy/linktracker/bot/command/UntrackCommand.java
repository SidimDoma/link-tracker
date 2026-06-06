package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.dto.CommandResponse;
import backend.academy.linktracker.bot.service.StateService;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(3)
@RequiredArgsConstructor
public class UntrackCommand implements Command {

    private final TelegramBot bot;
    private final StateService stateService;

    @Override
    public String name() {
        return "/untrack";
    }

    @Override
    public String description() {
        return "Прекратить отслеживание ссылки";
    }

    @Override
    public CommandResponse handle(Update update) {
        var chatId = update.message().chat().id();

        stateService.setState(chatId, StateService.UserState.WAITING_FOR_UNTRACK_LINK);

        return new CommandResponse("Введите ссылку, которую хотите удалить из отслеживания:");
    }
}
