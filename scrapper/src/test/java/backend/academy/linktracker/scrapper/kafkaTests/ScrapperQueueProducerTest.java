package backend.academy.linktracker.scrapper.kafkaTests;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.scrapper.client.KafkaLinkUpdatesSender;
import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.dto.UpdateDetail;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {"app.scheduler.enable=false", "spring.cache.type=none"})
class ScrapperQueueProducerTest extends KafkaIntegrationTest {

    @Autowired
    private KafkaLinkUpdatesSender producer;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${app.kafka.topic-name}")
    private String topic;

    @Test
    void shouldSendMessageToKafkaTopic() throws Exception {
        UpdateDetail detail =
                new UpdateDetail("Danil Kolbasenko", "New Commit", "Fixed bugs", OffsetDateTime.now(), "GIT_COMMIT");
        LinkUpdate update = new LinkUpdate(1L, "http://test.com", detail, 123L);

        try (Consumer<String, String> consumer = createTestConsumer()) {
            consumer.subscribe(Collections.singletonList(topic));

            consumer.poll(Duration.ofMillis(500));

            producer.sendUpdate(update);

            ConsumerRecord<String, String> record = pollRecord(consumer);

            assertThat(record).isNotNull();
            LinkUpdate receivedUpdate = objectMapper.readValue(record.value(), LinkUpdate.class);

            assertThat(receivedUpdate.id()).isEqualTo(update.id());
        }
    }

    @Test
    void shouldHandleBatchOfMessages() throws Exception {
        int batchSize = 5;
        List<LinkUpdate> updates = new ArrayList<>();
        for (int i = 0; i < batchSize; i++) {
            updates.add(new LinkUpdate(
                    (long) i,
                    "http://test" + i + ".com",
                    new UpdateDetail("Auth", "Title", "Content", OffsetDateTime.now(), "TYPE"),
                    123L));
        }

        try (Consumer<String, String> consumer = createTestConsumer()) {
            consumer.subscribe(Collections.singletonList(topic));

            consumer.poll(Duration.ofMillis(1000));

            updates.forEach(producer::sendUpdate);

            List<LinkUpdate> receivedUpdates = new ArrayList<>();

            org.awaitility.Awaitility.await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(100));
                for (ConsumerRecord<String, String> record : records) {
                    receivedUpdates.add(objectMapper.readValue(record.value(), LinkUpdate.class));
                }
                assertThat(receivedUpdates).hasSize(batchSize);
            });

            for (int i = 0; i < batchSize; i++) {
                assertThat(receivedUpdates.get(i).id()).isEqualTo((long) i);
            }
        }
    }

    private ConsumerRecord<String, String> pollRecord(Consumer<String, String> consumer) {
        for (int i = 0; i < 20; i++) {
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(500));
            if (!records.isEmpty()) {
                return records.iterator().next();
            }
        }
        return null;
    }

    private Consumer<String, String> createTestConsumer() {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "scrapper-test-group-" + UUID.randomUUID());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);

        return new KafkaConsumer<>(props);
    }
}
