package backend.academy.linktracker.scrapper.domain.repository;

import backend.academy.linktracker.scrapper.domain.Link;
import java.time.OffsetDateTime;
import java.util.List;

public interface LinkRepository {
    Long add(String url);

    void subscribe(long tgChatId, long linkId);

    void unsubscribe(long tgChatId, String url);

    List<Link> findAllByChatId(long tgChatId);

    List<Link> findOldest(OffsetDateTime threshold, int limit);

    void updateLastCheckTime(long linkId, OffsetDateTime time);

    List<Long> findChatsByLinkId(long linkId);

    void addTags(long chatId, long linkId, List<String> tags);

    List<String> findTags(long chatId, long linkId);

    void updateLastUpdateTime(long linkId, OffsetDateTime time);
}
