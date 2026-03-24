package backend.academy.linktracker.scrapper;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app", ignoreUnknownFields = false)
public record ApplicationConfig(Github github, Stackoverflow stackoverflow, Clients clients) {
    public record Github(String token) {}

    public record Stackoverflow(String key, String accessToken) {}

    public record Clients(String githubUrl, String stackoverflowUrl, String botUrl) {}
}
