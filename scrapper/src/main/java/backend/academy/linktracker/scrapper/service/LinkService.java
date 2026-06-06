package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.ApplicationConfig;
import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.domain.repository.ChatRepository;
import backend.academy.linktracker.scrapper.domain.repository.LinkRepository;
import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@RequiredArgsConstructor
@Service
public class LinkService {

    private final LinkRepository linkRepository;
    private final ChatRepository chatRepository;
    private final ApplicationConfig config;

    @Transactional
    @CacheEvict(value = "links", key = "#chatId")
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
    @CacheEvict(value = "links", key = "#chatId")
    public void removeLink(long chatId, String url) {
        if (!chatRepository.exists(chatId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Чат не зарегистрирован");
        }

        linkRepository.unsubscribe(chatId, url);
    }

    @Cacheable(value = "links", key = "#chatId")
    public List<Link> getLinks(long chatId) {
        return linkRepository.findAllByChatId(chatId);
    }

    public void updateLastChecked(long linkId, OffsetDateTime time) {
        linkRepository.updateLastCheckTime(linkId, time);
    }

    public List<Link> getLinksToUpdate(int limit) {
        OffsetDateTime threshold = OffsetDateTime.now().minus(config.scheduler().forceCheckDelay());
        return linkRepository.findOldest(threshold, limit);
    }

    public List<Long> getChatsForLink(long linkId) {
        return linkRepository.findChatsByLinkId(linkId);
    }

    public void clear() {
        // Пустой метод для ScrapperIntegrationTest
    }

    public void updateLastUpdateTime(Long id, OffsetDateTime time) {
        linkRepository.updateLastUpdateTime(id, time);
    }
}
