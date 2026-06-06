package backend.academy.linktracker.bot;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app", ignoreUnknownFields = false)
public record ApplicationConfig(String scrapperUrl, Telegram telegram, boolean useQueue, Kafka kafka) {
    public record Telegram(String token, String url, String updateListenerSleep, boolean debug) {}

    public record Kafka(String topicName, String consumerGroupId) {}
}
