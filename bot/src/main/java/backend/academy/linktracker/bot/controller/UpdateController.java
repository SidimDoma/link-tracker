package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.dto.UpdateDetail;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.SendMessage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/updates")
@RequiredArgsConstructor
public class UpdateController {

    private final TelegramBot bot;

    @PostMapping
    public ResponseEntity<Void> handleUpdate(@Valid @RequestBody LinkUpdate update) {
        if (update.chatId() == null) {
            log.warn("Received update with null chatId");
            return ResponseEntity.badRequest().build();
        }

        UpdateDetail det = update.detail();
        String messageText;

        if (det != null) {
            messageText = String.format(
                    "Обнаружено обновление по ссылке:%n%n%s%n"
                            + "Автор: %s%n"
                            + "Тип: %s%n"
                            + "Заголовок: %s%n%n"
                            + "%s",
                    safeFormat(update.url()),
                    safeFormat(det.author()),
                    det.eventType(),
                    safeFormat(det.title()),
                    safeFormat(det.contentPreview()));
        } else {
            messageText = "Обнаружено обновление по ссылке:%n" + update.url();
        }

        try {
            bot.execute(new SendMessage(update.chatId(), messageText).parseMode(ParseMode.HTML));
        } catch (Exception e) {
            log.error("Failed to send message to Telegram for chat: {}", update.chatId(), e);
            return ResponseEntity.internalServerError().build();
        }

        return ResponseEntity.ok().build();
    }

    private String safeFormat(String text) {
        if (text == null) return "не указано";
        return text.replace("_", "\\_");
    }
}
