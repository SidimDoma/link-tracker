package backend.academy.linktracker.bot;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.command.ListCommand;
import backend.academy.linktracker.bot.dto.TrackedLinkResponse;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ListCommandTest {

    @Mock
    private TelegramBot bot;

    @Mock
    private ScrapperClient client;

    @InjectMocks
    private ListCommand command;

    @Test
    void shouldReturnLinks() {
        // Given
        Update update = mock(Update.class);
        Message message = mock(Message.class);
        Chat chat = mock(Chat.class);

        when(update.message()).thenReturn(message);
        when(message.chat()).thenReturn(chat);
        when(chat.id()).thenReturn(1L);

        List<TrackedLinkResponse> links =
                List.of(new TrackedLinkResponse("https://github.com/test/repo", List.of("tag")));

        when(client.getLinks(1L)).thenReturn(links);

        var response = command.handle(update);

        assertThat(response.message()).contains("https://github.com/test/repo");
        assertThat(response.message()).contains("tag");

        verifyNoInteractions(bot);
    }
}
