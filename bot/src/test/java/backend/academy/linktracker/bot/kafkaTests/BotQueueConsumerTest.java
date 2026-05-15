package backend.academy.linktracker.bot.kafkaTests;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.dto.UpdateDetail;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class BotQueueConsumerTest extends KafkaIntegrationTest {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @MockitoBean
    private TelegramBot telegramBot;

    @Value("${app.kafka.topic-name}")
    private String topic;

    @Test
    void shouldProcessFullFlowFromKafkaToTelegram() {
        UpdateDetail detail =
                new UpdateDetail("Author", "New Commit", "Fixed bugs", OffsetDateTime.now(), "GIT_COMMIT");
        LinkUpdate update = new LinkUpdate(1L, "http://test.com", detail, 123L);

        kafkaTemplate.send(topic, update);

        ArgumentCaptor<SendMessage> captor = ArgumentCaptor.forClass(SendMessage.class);

        verify(telegramBot, timeout(10000)).execute(captor.capture());

        SendMessage result = captor.getValue();
        assertThat(result.getParameters().get("chat_id")).isEqualTo(123L);
        assertThat(result.getParameters().get("text").toString()).contains("New Commit");
        assertThat(result.getParameters().get("text").toString()).contains("Fixed bugs");
    }
}
