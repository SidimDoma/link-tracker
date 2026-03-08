package backend.academy.linktracker.scrapper.service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TgChatService {

    private final Set<Long> chats = ConcurrentHashMap.newKeySet();

    public void register(long id) {
        chats.add(id);
    }

    public void delete(long id) {

        if (!chats.contains(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        chats.remove(id);
    }

    public boolean exists(long id) {
        return chats.contains(id);
    }
}
