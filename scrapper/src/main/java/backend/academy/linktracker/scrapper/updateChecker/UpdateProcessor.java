package backend.academy.linktracker.scrapper.updateChecker;

import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.service.NotificationService;
import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class UpdateProcessor {

    private final UpdateCheckerRegistry registry;
    private final LinkService linkService;
    private final NotificationService notificationService;

    @Transactional
    public void process(Link link) {
        UpdateChecker checker = registry.getChecker(link.url());

        if (checker == null) {
            log.warn("No checker found for URL: {}", link.url());
            return;
        }

        try {
            checker.checkUpdates(link).ifPresent(detail -> {
                List<Long> chatIds = linkService.getChatsForLink(link.id());

                for (Long chatId : chatIds) {
                    LinkUpdate update = new LinkUpdate(link.id(), link.url(), detail, chatId);
                    notificationService.notifyUsers(update);
                }

                linkService.updateLastUpdateTime(link.id(), detail.createdAt());
            });
        } catch (Exception e) {
            log.error("Failed to process link {}: {}", link.url(), e.getMessage());
            throw e;
        } finally {
            linkService.updateLastChecked(link.id(), OffsetDateTime.now());
        }
    }
}
