package backend.academy.linktracker.bot.dispatcher;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.dto.CommandResponse;
import backend.academy.linktracker.bot.service.LinkValidator;
import backend.academy.linktracker.bot.service.StateService;
import com.pengrad.telegrambot.model.Update;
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

    public CommandResponse tryHandle(Update update) {
        if (update.message() == null || update.message().text() == null) {
            return null;
        }

        long chatId = update.message().chat().id();
        String text = update.message().text().trim();

        var state = stateService.getState(chatId);

        return switch (state) {
            case WAITING_FOR_LINK -> handleLink(chatId, text);
            case WAITING_FOR_TAGS -> handleTags(chatId, text);
            case WAITING_FOR_UNTRACK_LINK -> handleUntrack(chatId, text);
            default -> null; // Раньше было false
        };
    }

    private CommandResponse handleLink(long chatId, String url) {
        if (!LinkValidator.isValidLink(url)) {
            return new CommandResponse("Некорректная ссылка. Попробуйте ещё раз.");
        }

        stateService.saveTempLink(chatId, url);
        stateService.setState(chatId, StateService.UserState.WAITING_FOR_TAGS);

        return new CommandResponse("Введите теги через запятую (или '-' если без тегов):");
    }

    private CommandResponse handleTags(long chatId, String input) {
        String url = stateService.getTempLink(chatId);

        if (url == null) {
            stateService.clearState(chatId);
            return new CommandResponse("Ошибка состояния. Начните заново через /track");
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
            stateService.clearState(chatId);
            return new CommandResponse("Ссылка добавлена.");
        } catch (HttpClientErrorException.Conflict e) {
            stateService.clearState(chatId);
            return new CommandResponse("Ссылка уже отслеживается");
        } catch (Exception e) {
            stateService.clearState(chatId);
            return new CommandResponse("Ошибка при добавлении ссылки");
        }
    }

    private CommandResponse handleUntrack(long chatId, String url) {
        if (!LinkValidator.isValidLink(url)) {
            return new CommandResponse("Некорректная ссылка. Попробуйте ещё раз.");
        }

        try {
            boolean removed = scrapperClient.removeLink(chatId, url);
            stateService.clearState(chatId);
            if (removed) {
                return new CommandResponse("Ссылка удалена из отслеживания.");
            } else {
                return new CommandResponse("Эта ссылка не отслеживается.");
            }
        } catch (Exception e) {
            stateService.clearState(chatId);
            return new CommandResponse("Не удалось удалить ссылку.");
        }
    }
}
