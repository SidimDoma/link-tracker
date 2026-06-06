package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.dto.LinkUpdatesSender;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@ConditionalOnProperty(prefix = "app", name = "use-queue", havingValue = "false", matchIfMissing = true)
@RequiredArgsConstructor
public class HttpLinkUpdatesSender implements LinkUpdatesSender {
    private final RestClient botRestClient;

    public void sendUpdate(LinkUpdate update) {
        botRestClient.post().uri("/updates").body(update).retrieve().toBodilessEntity();
    }
}
