package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.dto.LinkUpdatesSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationService {

    private final LinkUpdatesSender updatesSender;

    public void notifyUsers(LinkUpdate update) {
        try {
            updatesSender.sendUpdate(update);

            log.info("Sent update for link {} to user {}", update.url(), update.chatId());
        } catch (Exception e) {
            log.error("Failed to send notification for link {}: {}", update.id(), e.getMessage());
        }
    }
}
