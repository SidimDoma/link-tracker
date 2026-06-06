package backend.academy.linktracker.scrapper.domain.repository.jdbc;

import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.domain.repository.LinkRepository;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(prefix = "app", name = "database-access-type", havingValue = "jdbc")
@RequiredArgsConstructor
public class JdbcLinkRepository implements LinkRepository {
    private final JdbcClient jdbcClient;

    private final RowMapper<Link> linkRowMapper = (rs, rowNum) -> {
        java.sql.Array tagsArray = rs.getArray("tags");
        List<String> tags = (tagsArray != null) ? Arrays.asList((String[]) tagsArray.getArray()) : List.of();

        return new Link(
                rs.getLong("id"),
                rs.getString("url"),
                rs.getObject("last_check_time", OffsetDateTime.class),
                rs.getObject("last_update_time", OffsetDateTime.class),
                rs.getObject("created_at", OffsetDateTime.class),
                tags);
    };

    @Override
    public Long add(String url) {

        return jdbcClient
                .sql("INSERT INTO links (url, last_check_time) VALUES (?, NOW()) RETURNING id")
                .param(url)
                .query(Long.class)
                .single();
    }

    @Override
    public void subscribe(long chatId, long linkId) {
        jdbcClient
                .sql("INSERT INTO subscriptions (chat_id, link_id) "
                        + "VALUES ((SELECT id FROM chats WHERE tg_chat_id = ?), ?) ON CONFLICT DO NOTHING")
                .params(chatId, linkId)
                .update();
    }

    @Override
    public void unsubscribe(long chatId, String url) {
        jdbcClient
                .sql("DELETE FROM subscriptions WHERE chat_id = (SELECT id FROM chats WHERE tg_chat_id = ?) "
                        + "AND link_id = (SELECT id FROM links WHERE url = ?)")
                .params(chatId, url)
                .update();
    }

    @Override
    public List<Link> findAllByChatId(long chatId) {

        String sql = """
    SELECT l.*, array_agg(lt.tag_name) FILTER (WHERE lt.tag_name IS NOT NULL) as tags
    FROM links l
    JOIN subscriptions s ON l.id = s.link_id
    JOIN chats c ON s.chat_id = c.id
    LEFT JOIN link_tags lt ON l.id = lt.link_id AND c.id = lt.chat_id
    WHERE c.tg_chat_id = ?
    GROUP BY l.id
    """;

        return jdbcClient.sql(sql).param(chatId).query(linkRowMapper).list();
    }

    @Override
    public List<Link> findOldest(OffsetDateTime threshold, int limit) {
        return jdbcClient
                .sql("SELECT *, ARRAY[]::text[] as tags FROM links "
                        + "WHERE last_check_time < ? OR last_check_time IS NULL "
                        + "ORDER BY last_check_time ASC LIMIT ?")
                .params(threshold, limit)
                .query(linkRowMapper)
                .list();
    }

    @Override
    public void updateLastCheckTime(long linkId, OffsetDateTime time) {
        jdbcClient
                .sql("UPDATE links SET last_check_time = ? WHERE id = ?")
                .params(time, linkId)
                .update();
    }

    @Override
    public List<Long> findChatsByLinkId(long linkId) {
        return jdbcClient
                .sql("SELECT c.tg_chat_id FROM subscriptions s JOIN chats c ON s.chat_id = c.id "
                        + "WHERE s.link_id = ?")
                .param(linkId)
                .query(Long.class)
                .list();
    }

    @Override
    public void addTags(long chatId, long linkId, List<String> tags) {
        String sql = """
        INSERT INTO link_tags (chat_id, link_id, tag_name)
        VALUES ((SELECT id FROM chats WHERE tg_chat_id = ?), ?, ?)
        ON CONFLICT DO NOTHING
        """;

        for (String tag : tags) {
            jdbcClient.sql(sql).params(chatId, linkId, tag).update();
        }
    }

    @Override
    public List<String> findTags(long chatId, long linkId) {
        return jdbcClient
                .sql("SELECT tag_name FROM link_tags WHERE chat_id = ? AND link_id = ?")
                .params(chatId, linkId)
                .query(String.class)
                .list();
    }

    @Override
    public void updateLastUpdateTime(long linkId, OffsetDateTime time) {
        jdbcClient
                .sql("UPDATE links SET last_update_time = ? WHERE id = ?")
                .params(time, linkId)
                .update();
    }
}
