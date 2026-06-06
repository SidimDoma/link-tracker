package backend.academy.linktracker.scrapper.domain.repository.jpa;

import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.domain.entity.LinkEntity;
import backend.academy.linktracker.scrapper.domain.repository.LinkRepository;
import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(prefix = "app", name = "database-access-type", havingValue = "jpa")
public interface JpaLinkRepository extends JpaRepository<LinkEntity, Long>, LinkRepository {

    @Override
    default Long add(String url) {
        LinkEntity entity = new LinkEntity();
        entity.setUrl(url);
        entity.setCreatedAt(OffsetDateTime.now());
        return save(entity).getId();
    }

    @Override
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query(
            value = "INSERT INTO subscriptions (chat_id, link_id) "
                    + "VALUES ((SELECT id FROM chats WHERE tg_chat_id = :chatId), :linkId) "
                    + "ON CONFLICT DO NOTHING",
            nativeQuery = true)
    void subscribe(@Param("chatId") long chatId, @Param("linkId") long linkId);

    @Override
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query(
            value = "DELETE FROM subscriptions WHERE chat_id = (SELECT id FROM chats WHERE tg_chat_id = :chatId) "
                    + "AND link_id = (SELECT id FROM links WHERE url = :url)",
            nativeQuery = true)
    void unsubscribe(@Param("chatId") long chatId, @Param("url") String url);

    @Override
    default List<Link> findAllByChatId(@Param("chatId") long chatId) {
        return findAllEntitiesByChatId(chatId).stream()
                .map(e -> new Link(
                        e.getId(),
                        e.getUrl(),
                        e.getLastCheckTime(),
                        e.getLastUpdateTime(),
                        e.getCreatedAt(),
                        findTags(chatId, e.getId())))
                .toList();
    }

    @Query("SELECT l FROM LinkEntity l JOIN l.chats c WHERE c.tgChatId = :chatId")
    List<LinkEntity> findAllEntitiesByChatId(@Param("chatId") long chatId);

    @Override
    default List<Link> findOldest(OffsetDateTime threshold, int limit) {
        return findOldestEntities(threshold, PageRequest.of(0, limit)).stream()
                .map(e -> {
                    return new Link(
                            e.getId(),
                            e.getUrl(),
                            e.getLastCheckTime(),
                            e.getLastUpdateTime(),
                            e.getCreatedAt(),
                            List.of());
                })
                .toList();
    }

    @Query(
            "SELECT l FROM LinkEntity l WHERE l.lastCheckTime < :threshold OR l.lastCheckTime IS NULL ORDER BY l.lastCheckTime ASC")
    List<LinkEntity> findOldestEntities(@Param("threshold") OffsetDateTime threshold, Pageable pageable);

    @Override
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("UPDATE LinkEntity l SET l.lastCheckTime = :time WHERE l.id = :id")
    void updateLastCheckTime(@Param("id") long id, @Param("time") OffsetDateTime time);

    @Override
    @Query(
            value =
                    "SELECT c.tg_chat_id FROM subscriptions s JOIN chats c ON s.chat_id = c.id WHERE s.link_id = :linkId",
            nativeQuery = true)
    List<Long> findChatsByLinkId(@Param("linkId") long linkId);

    @Override
    default void addTags(long chatId, long linkId, List<String> tags) {
        if (tags != null) {
            tags.forEach(tag -> addTagNative(chatId, linkId, tag));
        }
    }

    @Modifying
    @Transactional
    @Query(
            value =
                    "INSERT INTO link_tags (chat_id, link_id, tag_name) VALUES (:chatId, :linkId, :tag) ON CONFLICT DO NOTHING",
            nativeQuery = true)
    void addTagNative(@Param("chatId") long chatId, @Param("linkId") long linkId, @Param("tag") String tag);

    @Override
    @Query(value = "SELECT tag_name FROM link_tags WHERE chat_id = :chatId AND link_id = :linkId", nativeQuery = true)
    List<String> findTags(@Param("chatId") long chatId, @Param("linkId") long linkId);

    @Override
    @Modifying
    @Transactional
    @Query("UPDATE LinkEntity l SET l.lastUpdateTime = :time WHERE l.id = :id")
    void updateLastUpdateTime(@Param("id") long id, @Param("time") OffsetDateTime time);
}
