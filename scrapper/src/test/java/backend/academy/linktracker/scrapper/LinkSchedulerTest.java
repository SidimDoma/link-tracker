package backend.academy.linktracker.scrapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.domain.repository.LinkRepository;
import backend.academy.linktracker.scrapper.scheduler.LinkScheduler;
import backend.academy.linktracker.scrapper.updateChecker.UpdateChecker;
import backend.academy.linktracker.scrapper.updateChecker.UpdateCheckerRegistry;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkSchedulerTest {

    @Mock
    private LinkRepository linkRepository;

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
        long chatId = 123L;
        Link link = new Link(
                1L,
                "https://github.com/test/repo",
                OffsetDateTime.now().minusHours(1),
                OffsetDateTime.now(),
                OffsetDateTime.now(),
                List.of());

        when(linkRepository.findOldest(any(), anyInt())).thenReturn(List.of(link));
        when(registry.getChecker(link.url())).thenReturn(checker);
        when(checker.hasUpdates(link)).thenReturn(true);
        when(linkRepository.findChatsByLinkId(link.id())).thenReturn(List.of(chatId));

        scheduler.checkUpdates();

        verify(botClient).sendUpdate(eq(chatId), eq(link.url()));
        verify(linkRepository).updateLastCheckTime(eq(link.id()), any());
    }

    @Test
    void shouldSkipIfNoChecker() {
        Link link =
                new Link(1L, "unknown", OffsetDateTime.now(), OffsetDateTime.now(), OffsetDateTime.now(), List.of());
        when(linkRepository.findOldest(any(), anyInt())).thenReturn(List.of(link));
        when(registry.getChecker(anyString())).thenReturn(null);

        scheduler.checkUpdates();

        verify(botClient, never()).sendUpdate(anyLong(), anyString());
        verify(linkRepository).updateLastCheckTime(eq(link.id()), any());
    }
}
