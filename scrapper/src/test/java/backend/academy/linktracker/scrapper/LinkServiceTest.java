package backend.academy.linktracker.scrapper;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.domain.repository.ChatRepository;
import backend.academy.linktracker.scrapper.domain.repository.LinkRepository;
import backend.academy.linktracker.scrapper.service.LinkService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkServiceTest {

    @Mock
    private LinkRepository linkRepository;

    @Mock
    private ChatRepository chatRepository;

    @InjectMocks
    private LinkService linkService;

    @Test
    void shouldAddLink() {
        long chatId = 1L;
        String url = "https://github.com/test/repo";
        List<String> tags = List.of("tag1");

        when(chatRepository.exists(chatId)).thenReturn(true);
        when(linkRepository.add(url)).thenReturn(10L);

        linkService.addLink(chatId, url, tags);

        verify(linkRepository).add(url);
        verify(linkRepository).subscribe(chatId, 10L);
        verify(linkRepository).addTags(chatId, 10L, tags);
    }
}
