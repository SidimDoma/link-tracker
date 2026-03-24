package backend.academy.linktracker.bot.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class StateService {

    /**
     * Состояния пользователя в процессе взаимодействия с ботом.
     */
    public enum UserState {
        /** Бот находится в режиме ожидания команды (ничего не ждет). */
        BASE,

        /** Бот ожидает от пользователя ввод URL-ссылки для добавления. */
        WAITING_FOR_LINK,

        /** Бот ожидает ввод тегов для ранее присланной ссылки. */
        WAITING_FOR_TAGS,

        /** Бот ожидает ссылку, которую пользователь хочет удалить из отслеживания. */
        WAITING_FOR_UNTRACK_LINK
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
