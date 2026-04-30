package backend.academy.linktracker.scrapper.kafkaTests;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import backend.academy.linktracker.scrapper.client.KafkaLinkUpdatesSender;
import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.dto.UpdateDetail;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ScrapperQueueProducerTest extends KafkaIntegrationTest {

    @Autowired
    private KafkaLinkUpdatesSender producer;

    @Value("${app.kafka.topic-name}")
    private String topic;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldSendMessageToKafkaTopic() throws Exception {
        UpdateDetail detail =
                new UpdateDetail("Danil Kolbasenko", "New Commit", "Fixed bugs", OffsetDateTime.now(), "GIT_COMMIT");
        LinkUpdate update = new LinkUpdate(1L, "http://test.com", detail, 123L);

        try (Consumer<String, String> consumer = createTestConsumer()) {
            consumer.subscribe(Collections.singletonList(topic));

            producer.sendUpdate(update);

            String rawJson = null;
            for (int i = 0; i < 10; i++) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(500));
                if (!records.isEmpty()) {
                    rawJson = records.iterator().next().value();
                    break;
                }
            }

            assertThat(rawJson).isNotNull();

            LinkUpdate receivedUpdate = objectMapper.readValue(rawJson, LinkUpdate.class);

            assertThat(receivedUpdate.id()).isEqualTo(update.id());
            assertThat(receivedUpdate.chatId()).isEqualTo(123L);
            assertThat(receivedUpdate.detail().author()).isEqualTo("Danil Kolbasenko");
        }
    }

    private Consumer<String, String> createTestConsumer() {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "test-group-" + System.currentTimeMillis());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);

        return new KafkaConsumer<>(props);
    }
}
