package backend.academy.linktracker.scrapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.service.TgChatService;
import backend.academy.linktracker.scrapper.service.TrackedLink;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkServiceTest {

    @Mock
    private TgChatService tgChatService;

    @InjectMocks
    private LinkService linkService;

    @Test
    void shouldAddLink() {
        long chatId = 1L;
        when(tgChatService.exists(chatId)).thenReturn(true);

        linkService.addLink(chatId, "https://github.com/test/repo", List.of());

        List<TrackedLink> links = linkService.getLinks(chatId);
        assertEquals(1, links.size());
    }
}
