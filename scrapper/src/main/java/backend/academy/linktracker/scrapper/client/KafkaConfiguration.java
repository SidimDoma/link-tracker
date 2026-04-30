package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.ApplicationConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfiguration {

    @Bean
    public NewTopic updatesTopic(ApplicationConfig config) {
        return TopicBuilder.name(config.kafka().topicName())
                .partitions(3)
                .replicas(3)
                .build();
    }
}
