package backend.academy.linktracker.scrapper.service;

import java.time.Instant;
import java.util.List;

public class TrackedLink {

    private String url;
    private List<String> tags;
    private Instant lastChecked;

    public TrackedLink(String url, List<String> tags, Instant lastChecked) {
        this.url = url;
        this.tags = tags;
        this.lastChecked = lastChecked;
    }

    public String getUrl() {
        return url;
    }

    public List<String> getTags() {
        return tags;
    }

    public Instant getLastChecked() {
        return lastChecked;
    }

    public void setLastChecked(Instant lastChecked) {
        this.lastChecked = lastChecked;
    }
}
