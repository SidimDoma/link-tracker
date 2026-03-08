package backend.academy.linktracker.bot.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class StateService {

    public enum UserState {
        BASE, // Бот ничего не ждет
        WAITING_FOR_LINK, // Бот ждет URL
        WAITING_FOR_TAGS, // Бот ждет теги для введенного URL
        WAITING_FOR_UNTRACK_LINK // Ждем ссылку на untrack
    }

    private final Map<Long, UserState> userStates = new ConcurrentHashMap<>();

    private final Map<Long, String> tempLinks = new ConcurrentHashMap<>();

    public UserState getState(long chatId) {
        return userStates.getOrDefault(chatId, UserState.BASE);
    }

    public void setState(long chatId, UserState state) {
        userStates.put(chatId, state);
    }

    public void saveTempLink(long chatId, String url) {
        tempLinks.put(chatId, url);
    }

    public String getTempLink(long chatId) {
        return tempLinks.get(chatId);
    }

    public void clearState(long chatId) {
        userStates.remove(chatId);
        tempLinks.remove(chatId);
    }
}
