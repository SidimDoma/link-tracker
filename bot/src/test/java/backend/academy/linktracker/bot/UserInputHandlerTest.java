package backend.academy.linktracker.bot;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.dispatcher.UserInputHandler;
import backend.academy.linktracker.bot.dto.CommandResponse;
import backend.academy.linktracker.bot.service.StateService;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserInputHandlerTest {

    @Mock
    private StateService stateService;

    @Mock
    private TelegramBot bot;

    @InjectMocks
    private UserInputHandler handler;

    @Test
    void shouldAskForTagsAfterValidLink() {
        Update update = mock(Update.class);
        Message message = mock(Message.class);
        Chat chat = mock(Chat.class);

        when(update.message()).thenReturn(message);
        when(message.chat()).thenReturn(chat);
        when(chat.id()).thenReturn(1L);
        when(message.text()).thenReturn("https://github.com/test/repo");

        when(stateService.getState(1L)).thenReturn(StateService.UserState.WAITING_FOR_LINK);

        CommandResponse response = handler.tryHandle(update);

        verify(stateService).saveTempLink(1L, "https://github.com/test/repo");

        assertThat(response).isNotNull();

        assertThat(response.message()).contains("Введите теги");

        verifyNoInteractions(bot);
    }
}
