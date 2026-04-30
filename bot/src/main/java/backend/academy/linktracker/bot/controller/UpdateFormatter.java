package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.dto.UpdateDetail;
import org.springframework.stereotype.Service;

@Service
public class UpdateFormatter {

    public String formatMessage(LinkUpdate update) {
        UpdateDetail det = update.detail();
        if (det != null) {
            return String.format(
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
        }
        return "Обнаружено обновление по ссылке:%n" + update.url();
    }

    private String safeFormat(String text) {
        if (text == null) return "не указано";
        return text.replace("_", "\\_");
    }
}
