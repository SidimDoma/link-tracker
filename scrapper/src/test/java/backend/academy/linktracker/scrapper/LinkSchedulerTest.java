package backend.academy.linktracker.scrapper;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.scheduler.LinkScheduler;
import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.updateChecker.UpdateProcessor;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkSchedulerTest {

    @Mock
    private LinkService linkService;

    @Mock
    private ApplicationConfig config;

    @Mock
    private UpdateProcessor updateProcessor;

    private final ExecutorService scrapperExecutor = Executors.newSingleThreadExecutor();

    private LinkScheduler scheduler;

    @BeforeEach
    void setUp() {
        lenient().when(config.batchSize()).thenReturn(10);

        lenient().when(linkService.getLinksToUpdate(anyInt())).thenReturn(Collections.emptyList());

        scheduler = new LinkScheduler(linkService, config, updateProcessor, scrapperExecutor);
    }

    @Test
    void shouldProcessLinksSuccessfully() {
        Link link = new Link(1L, "https://github.com", null, null, null, List.of());
        when(linkService.getLinksToUpdate(10)).thenReturn(List.of(link));

        scheduler.checkUpdates();

        verify(updateProcessor, timeout(1000)).process(link);
        verify(linkService).getLinksToUpdate(10);
    }

    @Test
    void shouldHandleExceptionInAsyncProcess() {
        Link link = new Link(1L, "https://bad-url.com", null, null, null, List.of());
        when(linkService.getLinksToUpdate(10)).thenReturn(List.of(link));
        doThrow(new RuntimeException("Ошибка обработки")).when(updateProcessor).process(any());
        scheduler.checkUpdates();
        verify(updateProcessor, timeout(1000)).process(link);
    }

    @Test
    void shouldDoNothingWhenNoLinks() {
        when(linkService.getLinksToUpdate(anyInt())).thenReturn(Collections.emptyList());

        scheduler.checkUpdates();

        verifyNoInteractions(updateProcessor);
    }

    @Test
    void shouldContinueProcessingWhenOneLinkFails() {
        Link badLink = new Link(1L, "https://github.com/fail", null, null, null, List.of());
        Link goodLink = new Link(2L, "https://github.com/ok", null, null, null, List.of());

        when(linkService.getLinksToUpdate(10)).thenReturn(List.of(badLink, goodLink));

        doThrow(new RuntimeException("API Error")).when(updateProcessor).process(badLink);
        doNothing().when(updateProcessor).process(goodLink);

        scheduler.checkUpdates();

        verify(updateProcessor, timeout(1000)).process(badLink);
        verify(updateProcessor, timeout(1000)).process(goodLink);

        verify(linkService, timeout(1000)).updateLastChecked(eq(1L), any());
        verify(linkService, timeout(1000)).updateLastChecked(eq(2L), any());
    }

    @Test
    void shouldUpdateLastCheckedEvenIfProcessFails() {
        Link link = new Link(1L, "https://github.com", null, null, null, List.of());
        when(linkService.getLinksToUpdate(10)).thenReturn(List.of(link));

        doThrow(new RuntimeException("Fatal Error")).when(updateProcessor).process(any());

        scheduler.checkUpdates();

        verify(linkService, timeout(1000)).updateLastChecked(eq(1L), any());
    }
}
