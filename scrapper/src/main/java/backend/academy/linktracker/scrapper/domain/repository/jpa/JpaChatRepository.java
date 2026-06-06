package backend.academy.linktracker.scrapper.domain.repository.jpa;

import backend.academy.linktracker.scrapper.domain.entity.ChatEntity;
import backend.academy.linktracker.scrapper.domain.repository.ChatRepository;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(prefix = "app", name = "database-access-type", havingValue = "jpa")
public interface JpaChatRepository extends JpaRepository<ChatEntity, Long>, ChatRepository {

    void deleteByTgChatId(long tgChatId);

    boolean existsByTgChatId(long tgChatId);

    @Override
    default void add(long tgChatId) {
        if (!existsByTgChatId(tgChatId)) {
            save(new ChatEntity(tgChatId, OffsetDateTime.now()));
        }
    }

    @Override
    default void remove(long tgChatId) {
        deleteByTgChatId(tgChatId);
    }

    @Override
    default boolean exists(long tgChatId) {
        return existsByTgChatId(tgChatId);
    }

    @Override
    default List<Long> findAllIds() {
        return findAll().stream().map(ChatEntity::getTgChatId).toList();
    }
}
