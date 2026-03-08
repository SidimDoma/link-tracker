package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.dto.TrackedLinkResponse;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(4)
@RequiredArgsConstructor
public class ListCommand implements Command {

    private final TelegramBot bot;
    private final ScrapperClient scrapperClient;

    @Override
    public String name() {
        return "/list";
    }

    @Override
    public String description() {
        return "Показать список отслеживаемых ссылок";
    }

    @Override
    public void handle(Update update) {

        if (update.message() == null || update.message().chat() == null) {
            return;
        }

        long chatId = update.message().chat().id();

        List<TrackedLinkResponse> links;

        try {
            links = scrapperClient.getLinks(chatId);
        } catch (Exception e) {
            bot.execute(new SendMessage(chatId, "Ошибка соединения со Scrapper."));
            return;
        }

        if (links.isEmpty()) {
            bot.execute(new SendMessage(chatId, "У вас пока нет отслеживаемых ссылок."));
            return;
        }

        StringBuilder response = new StringBuilder("Ваши ссылки:\n");

        for (TrackedLinkResponse link : links) {
            response.append("• ").append(link.url());
            List<String> tags = link.tags();

            if (tags != null && !tags.isEmpty()) {
                response.append(" [").append(String.join(", ", tags)).append("]");
            }

            response.append("\n");
        }

        bot.execute(new SendMessage(chatId, response.toString()));
    }
}
