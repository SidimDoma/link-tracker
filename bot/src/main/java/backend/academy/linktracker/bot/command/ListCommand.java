package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.dto.CommandResponse;
import backend.academy.linktracker.bot.dto.TrackedLinkResponse;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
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
    public CommandResponse handle(Update update) {
        if (update.message() == null || update.message().chat() == null) {
            return new CommandResponse("");
        }

        long chatId = update.message().chat().id();

        try {
            List<TrackedLinkResponse> links = scrapperClient.getLinks(chatId);

            if (links.isEmpty()) {
                return new CommandResponse("У вас пока нет отслеживаемых ссылок.");
            }

            StringBuilder response = new StringBuilder("Ваши ссылки:\n");
            for (TrackedLinkResponse link : links) {
                response.append("• ").append(link.url());
                if (link.tags() != null && !link.tags().isEmpty()) {
                    response.append(" [").append(String.join(", ", link.tags())).append("]");
                }
                response.append("\n");
            }

            return new CommandResponse(response.toString());

        } catch (Exception e) {
            return new CommandResponse("Ошибка соединения со Scrapper.");
        }
    }
}
