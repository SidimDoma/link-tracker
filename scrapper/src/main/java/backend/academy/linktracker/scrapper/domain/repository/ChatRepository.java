package backend.academy.linktracker.scrapper.domain.repository;

import java.util.List;

public interface ChatRepository {
    void add(long tgChatId);

    void remove(long tgChatId);

    boolean exists(long tgChatId);

    List<Long> findAllIds();
}
