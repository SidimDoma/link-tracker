package backend.academy.linktracker.scrapper.service;

import java.time.OffsetDateTime;
import java.util.List;
import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.domain.repository.ChatRepository;
import backend.academy.linktracker.scrapper.domain.repository.LinkRepository;
import backend.academy.linktracker.scrapper.domain.repository.jdbc.JdbcChatRepository;
import backend.academy.linktracker.scrapper.domain.repository.jdbc.JdbcLinkRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@RequiredArgsConstructor
@Service
public class LinkService {

    private final LinkRepository linkRepository;
    private final ChatRepository chatRepository;

    @Transactional
    public void addLink(long chatId, String url, List<String> tags) {
        if (!chatRepository.exists(chatId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Чат не зарегистрирован");
        }

        Long linkId = linkRepository.add(url);
        linkRepository.subscribe(chatId, linkId);

        if (tags != null && !tags.isEmpty()) {
            linkRepository.addTags(chatId, linkId, tags);
        }
    }

    @Transactional
    public void removeLink(long chatId, String url) {
        if (!chatRepository.exists(chatId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Чат не зарегистрирован");
        }

        linkRepository.unsubscribe(chatId, url);
    }

    public List<Link> getLinks(long chatId) {
        return linkRepository.findAllByChatId(chatId);
    }

    public void updateLastChecked(long linkId, OffsetDateTime time) {
        linkRepository.updateLastCheckTime(linkId, time);
    }

    public List<Link> getLinksToUpdate(int limit) {
        OffsetDateTime threshold = OffsetDateTime.now().minusMinutes(5);
        return linkRepository.findOldest(threshold, limit);
    }

    public List<Long> getChatsForLink(long linkId) {
        return linkRepository.findChatsByLinkId(linkId);
    }

    public void clear() {
        // Пустой метод для ScrapperIntegrationTest
    }
}
