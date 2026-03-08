package backend.academy.linktracker.scrapper.scheduler;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.service.TrackedLink;
import backend.academy.linktracker.scrapper.updateChecker.UpdateChecker;
import backend.academy.linktracker.scrapper.updateChecker.UpdateCheckerRegistry;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LinkScheduler {

    private final LinkService linkService;
    private final UpdateCheckerRegistry registry;
    private final BotClient botClient;

    @Scheduled(fixedDelay = 60000)
    public void checkUpdates() {
        System.out.println("Checking updates...");
        System.out.println("Scheduler tick");

        linkService.getAll().forEach((chatId, links) -> {
            for (TrackedLink link : links) {

                System.out.println("Checking: " + link.getUrl());

                UpdateChecker checker = registry.getChecker(link.getUrl());

                if (checker == null) {
                    System.out.println("No checker for " + link.getUrl());
                    continue;
                }

                if (checker.hasUpdates(link)) {
                    System.out.println("Update found!");

                    botClient.sendUpdate(chatId, link.getUrl());
                    linkService.updateLastChecked(chatId, link.getUrl(), Instant.now());
                }
            }
        });
    }
}
