package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.dto.UpdateDetail;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.SendMessage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/updates")
@RequiredArgsConstructor
public class UpdateController {

    private final TelegramBot bot;

    @PostMapping
    public ResponseEntity<Void> handleUpdate(@Valid @RequestBody LinkUpdate update) {
        UpdateDetail det = update.detail();
        String messageText;

        if (det != null) {
            messageText = String.format(
                    "Обнаружено обновление по ссылке:%n%n" + "%s%n"
                            + "Автор:%s%n"
                            + "Тип: %s%n"
                            + "Заголовок: %s%n%n"
                            + "%s",
                    update.url().replace("_", "\\_"),
                    det.author().replace("_", "\\_"),
                    det.eventType(),
                    det.title().replace("_", "\\_"),
                    det.contentPreview().replace("_", "\\_"));
        } else {
            messageText = "Обнаружено обновление по ссылке:%n" + update.url();
        }

        bot.execute(new SendMessage(update.chatId(), messageText).parseMode(ParseMode.HTML));

        return ResponseEntity.ok().build();
    }
}
