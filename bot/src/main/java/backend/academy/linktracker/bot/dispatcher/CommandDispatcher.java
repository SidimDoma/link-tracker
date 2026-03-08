package backend.academy.linktracker.bot.dispatcher;

import backend.academy.linktracker.bot.command.Command;
import backend.academy.linktracker.bot.command.UnknownCommand;
import backend.academy.linktracker.bot.service.StateService;
import com.pengrad.telegrambot.model.Update;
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

    private Map<String, Command> commandMap;

    @PostConstruct
    public void init() {
        commandMap = commands.stream().collect(Collectors.toMap(Command::name, c -> c));
    }

    public void dispatch(Update update) {
        if (update.message() == null || update.message().text() == null) {
            return;
        }

        String text = update.message().text().trim();

        if (text.startsWith("/")) {
            stateService.clearState(update.message().chat().id());
            String commandName = text.split("\\s+")[0];
            Command command = commandMap.getOrDefault(commandName, unknownCommand);
            command.handle(update);
            return;
        }

        boolean handled = userInputHandler.tryHandle(update);
        if (handled) return;

        unknownCommand.handle(update);
    }
}
