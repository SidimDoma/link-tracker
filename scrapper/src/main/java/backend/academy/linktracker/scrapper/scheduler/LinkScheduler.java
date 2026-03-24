package backend.academy.linktracker.scrapper.scheduler;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.service.TrackedLink;
import backend.academy.linktracker.scrapper.updateChecker.UpdateChecker;
import backend.academy.linktracker.scrapper.updateChecker.UpdateCheckerRegistry;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LinkScheduler {

    private final LinkService linkService;
    private final UpdateCheckerRegistry registry;
    private final BotClient botClient;

    @Scheduled(fixedDelay = 60000)
    public void checkUpdates() {
        log.info("Starting link update check (Scheduler tick)");

        Map<TrackedLink, List<Long>> linkToChats = new HashMap<>();

        linkService.getAll().forEach((chatId, links) -> {
            for (TrackedLink link : links) {
                linkToChats.computeIfAbsent(link, k -> new ArrayList<>()).add(chatId);
            }
        });

        linkToChats.forEach((link, chatIds) -> {
            log.debug("Checking unique link: {}", link.getUrl());

            UpdateChecker checker = registry.getChecker(link.getUrl());
            if (checker == null) {
                log.warn("No suitable update checker found for URL: {}", link.getUrl());
                return;
            }

            try {
                if (checker.hasUpdates(link)) {
                    log.info("Update detected for link: {}. Notifying {} users", link.getUrl(), chatIds.size());

                    for (Long chatId : chatIds) {
                        botClient.sendUpdate(chatId, link.getUrl());
                        linkService.updateLastChecked(chatId, link.getUrl(), Instant.now());
                    }
                }
            } catch (Exception e) {
                log.error("Error while checking updates for unique link {}", link.getUrl(), e);
            }
        });

        log.info("Update check finished.");
    }
}
