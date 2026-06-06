package backend.academy.linktracker.scrapper.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

public record GitHubResponse(@JsonProperty("updated_at") Instant updatedAt) {}
