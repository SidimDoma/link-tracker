package backend.academy.linktracker.bot.dispatcher;

import backend.academy.linktracker.bot.command.Command;
import com.pengrad.telegrambot.model.Update;
import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CommandDispatcher {

    private final List<Command> commands;
    private final backend.academy.linktracker.bot.command.UnknownCommand unknownCommand;

    private Map<String, Command> commandMap;

    @PostConstruct
    public void init() {
        commandMap = new HashMap<>();
        for (Command command : commands) {
            commandMap.put(command.name(), command);
        }
    }

    public void dispatch(Update update) {
        if (update.message() == null || update.message().text() == null) {
            return;
        }

        String text = update.message().text().trim();
        String commandName = text.split("\\s+")[0];

        Command command = commandMap.getOrDefault(commandName, unknownCommand);
        command.handle(update);
    }
}
