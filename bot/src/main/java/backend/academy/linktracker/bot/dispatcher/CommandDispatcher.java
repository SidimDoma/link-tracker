package backend.academy.linktracker.bot.dispatcher;

import backend.academy.linktracker.bot.command.Command;
import backend.academy.linktracker.bot.command.UnknownCommand;
import backend.academy.linktracker.bot.dto.CommandResponse;
import backend.academy.linktracker.bot.service.StateService;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CommandDispatcher {

    private final List<Command> commands;
    private final UnknownCommand unknownCommand;
    private final UserInputHandler userInputHandler;
    private final StateService stateService;
    private final TelegramBot bot;

    private Map<String, Command> commandMap;

    @PostConstruct
    public void init() {
        commandMap = commands.stream().collect(Collectors.toMap(Command::name, c -> c));
    }

    public void dispatch(Update update) {
        if (update.message() == null || update.message().text() == null) return;

        long chatId = update.message().chat().id();
        String text = update.message().text();

        if (text.startsWith("/")) {
            String commandName = text.split("\\s+")[0];
            Command command = commandMap.getOrDefault(commandName, unknownCommand);
            CommandResponse resp = command.handle(update);
            bot.execute(new SendMessage(chatId, resp.message()));
            return;
        }

        CommandResponse inputResp = userInputHandler.tryHandle(update);
        if (inputResp != null) {
            bot.execute(new SendMessage(chatId, inputResp.message()));
            return;
        }

        CommandResponse unknownResp = unknownCommand.handle(update);
        bot.execute(new SendMessage(chatId, unknownResp.message()));
    }
}
