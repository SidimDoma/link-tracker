package backend.academy.linktracker.bot.kafkaTests;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import backend.academy.linktracker.bot.controller.KafkaUpdateHandler;
import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.dto.UpdateDetail;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.pengrad.telegrambot.TelegramBot;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.core.KafkaTemplate;

@SpringBootTest(properties = {"app.use-queue=true", "spring.main.allow-bean-definition-overriding=true"})
@Import(BotQueueConsumerTest.TestConfig.class)
class BotQueueConsumerTest extends KafkaIntegrationTest {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private KafkaUpdateHandler updateHandler;

    @Value("${app.kafka.topic-name}")
    private String topic;

    @TestConfiguration
    static class TestConfig {
        @Bean
        @Primary
        public ObjectMapper objectMapper() {
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            return mapper;
        }

        @Bean
        @Primary
        public KafkaUpdateHandler kafkaUpdateHandler() {
            return Mockito.mock(KafkaUpdateHandler.class);
        }

        @Bean
        @Primary
        public TelegramBot telegramBot() {
            return Mockito.mock(TelegramBot.class);
        }
    }

    @Test
    void shouldReceiveAndParseMessageCorrectly() throws Exception {
        Mockito.reset(updateHandler);

        UpdateDetail detail = new UpdateDetail("Author", "Title", "Content", OffsetDateTime.now(), "EVENT");
        LinkUpdate update = new LinkUpdate(1L, "http://test.com", detail, 123L);
        String jsonMessage = objectMapper.writeValueAsString(update);

        kafkaTemplate.send(topic, jsonMessage);

        verify(updateHandler, timeout(10000).times(1)).handleUpdate(any(LinkUpdate.class));
    }
}
