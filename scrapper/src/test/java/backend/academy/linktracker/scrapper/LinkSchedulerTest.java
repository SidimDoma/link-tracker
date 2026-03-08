package backend.academy.linktracker.scrapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.scheduler.LinkScheduler;
import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.service.TrackedLink;
import backend.academy.linktracker.scrapper.updateChecker.UpdateChecker;
import backend.academy.linktracker.scrapper.updateChecker.UpdateCheckerRegistry;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkSchedulerTest {

    @Mock
    private LinkService linkService;

    @Mock
    private UpdateCheckerRegistry registry;

    @Mock
    private UpdateChecker checker;

    @Mock
    private BotClient botClient;

    @InjectMocks
    private LinkScheduler scheduler;

    @Test
    void shouldSendUpdateIfChanged() {

        long chatId = 1L;

        TrackedLink link = new TrackedLink(
                "https://github.com/test/repo", List.of(), Instant.now().minusSeconds(3600));

        Map<Long, List<TrackedLink>> data = Map.of(chatId, List.of(link));

        when(linkService.getAll()).thenReturn(data);
        when(registry.getChecker(link.getUrl())).thenReturn(checker);
        when(checker.hasUpdates(link)).thenReturn(true);

        scheduler.checkUpdates();

        verify(botClient).sendUpdate(chatId, link.getUrl());
        verify(linkService).updateLastChecked(eq(chatId), eq(link.getUrl()), any());
    }

    @Test
    void shouldSkipIfNoChecker() {

        TrackedLink link = new TrackedLink("unknown", List.of(), Instant.now());
        when(linkService.getAll()).thenReturn(Map.of(1L, List.of(link)));
        when(registry.getChecker(link.getUrl())).thenReturn(null);

        scheduler.checkUpdates();

        verify(botClient, never()).sendUpdate(anyLong(), anyString());
    }
}
