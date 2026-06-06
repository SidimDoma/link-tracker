package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.domain.repository.ChatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class TgChatService {

    private final ChatRepository chatRepository;

    public void register(long id) {
        chatRepository.add(id);
    }

    public void delete(long id) {
        if (!chatRepository.exists(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        chatRepository.remove(id);
    }

    public boolean exists(long id) {
        return chatRepository.exists(id);
    }
}
