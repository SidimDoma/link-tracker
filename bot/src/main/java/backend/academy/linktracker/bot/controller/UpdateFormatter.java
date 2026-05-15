package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.dto.UpdateDetail;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Service;

@Service
public class UpdateFormatter {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public String formatMessage(LinkUpdate update) {
        UpdateDetail det = update.detail();
        if (det != null) {
            return String.format(
                    "Обнаружено обновление!%n%n"
                            + "Тема: %s%n"
                            + "Ссылка: %s%n"
                            + "Автор: %s%n"
                            + "Тип: %s (%s)%n%n"
                            + "---%n"
                            + "%s",
                    safeFormat(det.title()),
                    update.url(),
                    safeFormat(det.author()),
                    det.eventType(),
                    det.createdAt().format(DATE_FORMATTER),
                    safeFormat(det.contentPreview()));
        }
        return "Обнаружено обновление по ссылке:\n" + update.url();
    }

    private String safeFormat(String text) {
        if (text == null) return "не указано";
        return text.replace("_", "\\_").replace("*", "\\*").replace("`", "\\`").replace("[", "\\[");
    }
}
