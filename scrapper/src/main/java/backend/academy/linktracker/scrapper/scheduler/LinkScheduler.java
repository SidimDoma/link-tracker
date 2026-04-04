package backend.academy.linktracker.scrapper.scheduler;

import backend.academy.linktracker.scrapper.ApplicationConfig;
import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.updateChecker.UpdateProcessor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LinkScheduler {

    private final LinkService linkService;
    private final ApplicationConfig config;
    private final UpdateProcessor updateProcessor;

    private final ExecutorService scrapperExecutor;

    @Scheduled(fixedDelayString = "${app.scheduler.interval}")
    public void checkUpdates() {
        log.info("Starting link update check");

        List<Link> linksToCheck = linkService.getLinksToUpdate(config.batchSize());
        if (linksToCheck.isEmpty()) return;

        List<String> failedLinks = Collections.synchronizedList(new ArrayList<>());

        var futures = linksToCheck.stream()
                .map(link -> CompletableFuture.runAsync(
                        () -> {
                            try {
                                updateProcessor.process(link);
                            } catch (Exception e) {
                                failedLinks.add(link.url() + " : " + e.getMessage());
                            }
                        },
                        scrapperExecutor))
                .toArray(CompletableFuture[]::new);

        CompletableFuture.allOf(futures).join();

        if (!failedLinks.isEmpty()) {
            log.error("Batch failed links: {}", failedLinks);
        }

        log.info("Update check finished.");
    }
}
    //    private void processLink(Link link) {
    //        try {
    //            UpdateChecker checker = registry.getChecker(link.url());
    //
    //            if (checker == null) {
    //                log.warn("No checker found for URL: {}", link.url());
    //                return;
    //            }
    //
    //            checker.checkUpdates(link).ifPresent(description -> {
    //                List<Long> chatIds = linkService.getChatsForLink(link.id());
    //                log.info("Update for {}. Notifying {} users", link.url(), chatIds.size());
    //
    //                for (Long chatId : chatIds) {
    //                    botClient.sendUpdate(chatId, link.url(), description);
    //                }
    //
    //                linkService.updateLastUpdateTime(link.id(), OffsetDateTime.now());
    //            });
    //
    //        } catch (HttpClientErrorException.NotFound e) {
    //            log.error("Resource not found (404): {}. Consider marking as broken.", link.url());
    //        } catch (Exception e) {
    //            log.error("Error during processing link {}: {}", link.url(), e.getMessage());
    //        } finally {
    //            try {
    //                linkService.updateLastChecked(link.id(), OffsetDateTime.now());
    //            } catch (Exception e) {
    //                log.error("Failed to update last checked time for link {}", link.id(), e);
    //            }
    //        }
    //    }
