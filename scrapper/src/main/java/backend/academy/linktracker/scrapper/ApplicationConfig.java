package backend.academy.linktracker.scrapper;

import backend.academy.linktracker.scrapper.dto.DatabaseAccessType;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app", ignoreUnknownFields = false)
public record ApplicationConfig(
        @NotNull Github github,
        @NotNull Stackoverflow stackoverflow,
        @NotNull Clients clients,
        @NotNull DatabaseAccessType databaseAccessType,
        @NotNull Scheduler scheduler,
        int batchSize,
        boolean useQueue,
        @NotNull KafkaConfig kafka,
        @NotNull CacheConfig cache) {
    public record Github(String token) {}

    public record Stackoverflow(String key, String accessToken) {}

    public record Clients(String githubUrl, String stackoverflowUrl, String botUrl) {}

    public record Scheduler(
            boolean enable,
            @NotNull Duration interval,
            @NotNull Duration forceCheckDelay,
            int threads) {}

    public record KafkaConfig(String bootstrapServers, String topicName) {}

    public record CacheConfig(@NotNull Duration ttl, String cacheName) {}
}
