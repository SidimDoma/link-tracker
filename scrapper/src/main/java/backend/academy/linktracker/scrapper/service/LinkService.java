package backend.academy.linktracker.scrapper.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@RequiredArgsConstructor
@Service
public class LinkService {

    private final TgChatService tgChatService;
    private final Map<Long, List<TrackedLink>> storage = new ConcurrentHashMap<>();

    public void addLink(Long chatId, String url, List<String> tags) {
        if (!tgChatService.exists(chatId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chat does not exist");
        }

        List<TrackedLink> links = storage.computeIfAbsent(chatId, id -> new ArrayList<>());

        boolean alreadyExists = links.stream().anyMatch(link -> link.getUrl().equals(url));

        if (alreadyExists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Link already tracked");
        }

        links.add(new TrackedLink(url, tags, Instant.now()));
    }

    public void updateLastChecked(long chatId, String url, Instant time) {
        List<TrackedLink> links = storage.get(chatId);
        if (links == null) return;

        for (TrackedLink link : links) {
            if (link.getUrl().equals(url)) {
                link.setLastChecked(time);
            }
        }
    }

    public void removeLink(long chatId, String url) {
        if (!tgChatService.exists(chatId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        List<TrackedLink> links = storage.get(chatId);
        if (links != null) {
            links.removeIf(l -> l.getUrl().equals(url));
        }
    }

    public List<TrackedLink> getLinks(long chatId) {
        return storage.getOrDefault(chatId, List.of());
    }

    public Map<Long, List<TrackedLink>> getAll() {
        return storage;
    }

    public void clear() {
        storage.clear();
    }
}
