package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationService {

    private final BotClient botClient;

    public void notifyUsers(LinkUpdate update) {
        List<Long> ids = (List<Long>) update.chatId();

        for (Long id : ids) {
            try {
                botClient.sendUpdate(new LinkUpdate(update.id(), update.url(), update.detail(), id));
            } catch (Exception e) {
                log.error("Failed to send notification to chat {}: {}", id, e.getMessage());
            }
        }
    }
}
