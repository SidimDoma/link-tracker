package backend.academy.linktracker.scrapper.domain.repository.jdbc;

import backend.academy.linktracker.scrapper.domain.repository.ChatRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(prefix = "app", name = "database-access-type", havingValue = "jdbc")
@RequiredArgsConstructor
public class JdbcChatRepository implements ChatRepository {
    private final JdbcClient jdbcClient;

    @Override
    public void add(long tgChatId) {
        jdbcClient
                .sql("INSERT INTO chats (tg_chat_id, created_at) VALUES (?, NOW()) ON CONFLICT DO NOTHING")
                .param(tgChatId)
                .update();
    }

    @Override
    public void remove(long tgChatId) {
        jdbcClient.sql("DELETE FROM chats WHERE tg_chat_id = ?").param(tgChatId).update();
    }

    @Override
    public boolean exists(long tgChatId) {
        return jdbcClient
                .sql("SELECT EXISTS(SELECT 1 FROM chats WHERE tg_chat_id = ?)")
                .param(tgChatId)
                .query(Boolean.class)
                .single();
    }

    @Override
    public List<Long> findAllIds() {
        return jdbcClient.sql("SELECT tg_chat_id FROM chats").query(Long.class).list();
    }
}
