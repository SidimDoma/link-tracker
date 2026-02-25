package backend.academy.linktracker.bot.command;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.request.SetMyCommands;
import jakarta.annotation.PostConstruct;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
@RequiredArgsConstructor
public class CommandRegistrer {

    private final TelegramBot bot;
    private final List<Command> commands;

    @PostConstruct
    public void register() {

        var telegramCommands = commands.stream()
                .filter(cmd -> !(cmd instanceof UnknownCommand))
                .map(cmd -> new BotCommand(cmd.name(), cmd.description()))
                .toArray(BotCommand[]::new);

        bot.execute(new SetMyCommands(telegramCommands));
    }
}
