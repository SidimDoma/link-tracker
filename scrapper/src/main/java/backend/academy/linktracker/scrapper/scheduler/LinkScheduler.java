package backend.academy.linktracker.scrapper.scheduler;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.updateChecker.UpdateChecker;
import backend.academy.linktracker.scrapper.updateChecker.UpdateCheckerRegistry;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LinkScheduler {

    private final LinkService linkService; // Работаем через сервис
    private final UpdateCheckerRegistry registry;
    private final BotClient botClient;

    @Scheduled(fixedDelayString = "${app.scheduler.interval}")
    public void checkUpdates() {
        log.info("Starting link update check");

        List<Link> linksToCheck = linkService.getLinksToUpdate(100);

        for (Link link : linksToCheck) {
            try {
                processLink(link);
            } catch (Exception e) {
                log.error("Unexpected error during processing link {}", link.url(), e);
            }
        }
        log.info("Update check finished.");
    }

    private void processLink(Link link) {
        UpdateChecker checker = registry.getChecker(link.url());

        if (checker != null) {
            try {
                if (checker.hasUpdates(link)) {
                    List<Long> chatIds = linkService.getChatsForLink(link.id());
                    log.info("Update for {}. Notifying {} users", link.url(), chatIds.size());

                    for (Long chatId : chatIds) {
                        botClient.sendUpdate(chatId, link.url());
                    }
                }
            } catch (Exception e) {
                log.error("Error checking link updates for {}", link.url(), e);
            }
        } else {
            log.warn("No checker found for URL: {}", link.url());
        }

        linkService.updateLastChecked(link.id(), OffsetDateTime.now());
    }
}
