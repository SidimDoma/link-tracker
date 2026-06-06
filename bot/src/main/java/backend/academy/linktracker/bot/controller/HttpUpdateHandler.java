package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.dto.UpdateHandler;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.SendMessage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/updates")
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app", name = "use-queue", havingValue = "false", matchIfMissing = true)
public class HttpUpdateHandler implements UpdateHandler {

    private final TelegramBot bot;
    private final UpdateFormatter updateFormatter;

    @Override
    @PostMapping
    public void handleUpdate(@Valid @RequestBody LinkUpdate update) {
        log.info(
                "HTTP Update received: {}", update.toString().replace("\n", " ").replace("\r", " "));
        processUpdate(update);
    }

    private void processUpdate(LinkUpdate update) {
        if (update.chatId() == null) {
            log.warn("Received update with null chatId");
            return;
        }

        String message = updateFormatter.formatMessage(update);
        SendMessage sendMessage = new SendMessage(update.chatId(), message);

        try {
            bot.execute(sendMessage.parseMode(ParseMode.HTML));
        } catch (Exception e) {
            log.error("Failed to send HTTP update to Telegram: {}", e.getMessage());
        }
    }
}
