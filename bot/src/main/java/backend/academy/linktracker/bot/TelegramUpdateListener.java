package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.dispatcher.CommandDispatcher;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "bot", name = "enabled", havingValue = "true", matchIfMissing = true)
public class TelegramUpdateListener {

    private final TelegramBot bot;
    private final CommandDispatcher dispatcher;

    @PostConstruct
    public void start() {
        bot.setUpdatesListener(updates -> {
            updates.forEach(dispatcher::dispatch);
            return UpdatesListener.CONFIRMED_UPDATES_ALL;
        });
    }
}
