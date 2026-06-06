package backend.academy.linktracker.bot.controller;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
@Slf4j
public class KafkaConfig {

    @Bean
    public DefaultErrorHandler errorHandler(KafkaTemplate<Object, Object> template) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(template, (record, ex) -> {
            log.error("Sending message to DLQ. Topic: {}, Error: {}", record.topic(), ex.getMessage());
            return new TopicPartition(record.topic() + ".dlq", record.partition());
        });

        FixedBackOff backOff = new FixedBackOff(2000L, 2);

        DefaultErrorHandler errorHandler = new DefaultErrorHandler(recoverer, backOff);

        errorHandler.addNotRetryableExceptions(
                jakarta.validation.ValidationException.class,
                org.springframework.messaging.handler.annotation.support.MethodArgumentNotValidException.class,
                org.springframework.kafka.support.serializer.DeserializationException.class);

        errorHandler.setRetryListeners((record, ex, deliveryAttempt) -> {
            log.warn(
                    "Retry attempt {} for message in topic {}, error: {}",
                    deliveryAttempt,
                    record.topic(),
                    ex.getMessage());
        });

        return errorHandler;
    }
}
