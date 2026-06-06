package backend.academy.linktracker.scrapper.scheduler;

import backend.academy.linktracker.scrapper.ApplicationConfig;
import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.updateChecker.UpdateProcessor;
import java.time.OffsetDateTime;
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
                            } finally {

                                linkService.updateLastChecked(link.id(), OffsetDateTime.now());
                            }
                        },
                        scrapperExecutor))
                .toArray(CompletableFuture[]::new);

        CompletableFuture.allOf(futures).join();

        if (!failedLinks.isEmpty()) {
            log.error("Batch check completed with errors. Failed links summary: {}", String.join(" | ", failedLinks));
        }

        log.info("Update check finished.");
    }
}
