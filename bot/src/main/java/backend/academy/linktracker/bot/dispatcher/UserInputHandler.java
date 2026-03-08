package backend.academy.linktracker.bot.dispatcher;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.service.LinkValidator;
import backend.academy.linktracker.bot.service.StateService;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

@Component
@RequiredArgsConstructor
public class UserInputHandler {

    private final StateService stateService;
    private final ScrapperClient scrapperClient;
    private final TelegramBot bot;

    public boolean tryHandle(Update update) {

        if (update.message() == null || update.message().text() == null) {
            return false;
        }

        long chatId = update.message().chat().id();
        String text = update.message().text().trim();

        var state = stateService.getState(chatId);

        return switch (state) {
            case WAITING_FOR_LINK -> {
                handleLink(chatId, text);
                yield true;
            }
            case WAITING_FOR_TAGS -> {
                handleTags(chatId, text);
                yield true;
            }
            case WAITING_FOR_UNTRACK_LINK -> {
                handleUntrack(chatId, text);
                yield true;
            }
            default -> false;
        };
    }

    private void handleLink(long chatId, String url) {

        if (!LinkValidator.isValidLink(url)) {

            bot.execute(new SendMessage(chatId, "Некорректная ссылка. Попробуйте ещё раз."));
            return;
        }

        stateService.saveTempLink(chatId, url);
        stateService.setState(chatId, StateService.UserState.WAITING_FOR_TAGS);

        bot.execute(new SendMessage(chatId, "Введите теги через запятую (или '-' если без тегов):"));
    }

    private void handleTags(long chatId, String input) {

        String url = stateService.getTempLink(chatId);

        if (url == null) {

            stateService.clearState(chatId);

            bot.execute(new SendMessage(chatId, "Ошибка состояния. Начните заново через /track"));
            return;
        }

        List<String> tags;

        if (input.equals("-")) {

            tags = List.of();

        } else {

            tags = Arrays.stream(input.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toList();
        }

        try {
            scrapperClient.addLink(chatId, url, tags);
            bot.execute(new SendMessage(chatId, "Ссылка добавлена."));

        } catch (HttpClientErrorException.Conflict e) {
            bot.execute(new SendMessage(chatId, "Ссылка уже отслеживается"));

        } catch (Exception e) {
            bot.execute(new SendMessage(chatId, "Ошибка при добавлении ссылки"));
        }

        stateService.clearState(chatId);
    }

    private void handleUntrack(long chatId, String url) {

        if (!LinkValidator.isValidLink(url)) {
            bot.execute(new SendMessage(chatId, "Некорректная ссылка. Попробуйте ещё раз."));
            return;
        }

        try {
            boolean removed = scrapperClient.removeLink(chatId, url);
            if (removed) {
                bot.execute(new SendMessage(chatId, "Ссылка удалена из отслеживания."));

            } else {
                bot.execute(new SendMessage(chatId, "Эта ссылка не отслеживается."));
            }

        } catch (Exception e) {
            bot.execute(new SendMessage(chatId, "Не удалось удалить ссылку."));
        }

        stateService.clearState(chatId);
    }
}
