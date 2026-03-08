package backend.academy.linktracker.bot.client;

import backend.academy.linktracker.bot.dto.AddLinkRequest;
import backend.academy.linktracker.bot.dto.RemoveLinkRequest;
import backend.academy.linktracker.bot.dto.TrackedLinkResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class ScrapperClient {

    private final RestClient restClient;

    public void registerChat(long chatId) {
        restClient.post().uri("/tg-chat/{id}", chatId).retrieve().toBodilessEntity();
    }

    public void addLink(long chatId, String url, List<String> tags) {

        AddLinkRequest request = new AddLinkRequest(chatId, url, tags);

        restClient.post().uri("/links").body(request).retrieve().toBodilessEntity();
    }

    public boolean removeLink(long chatId, String url) {
        RemoveLinkRequest request = new RemoveLinkRequest(chatId, url);

        try {
            restClient
                    .method(HttpMethod.DELETE)
                    .uri("/links")
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
            return true;

        } catch (HttpClientErrorException.NotFound e) {
            return false;
        }
    }

    public List<TrackedLinkResponse> getLinks(long chatId) {

        List<TrackedLinkResponse> links = restClient
                .get()
                .uri("/links/{chatId}", chatId)
                .retrieve()
                .body(new ParameterizedTypeReference<List<TrackedLinkResponse>>() {});

        return links == null ? List.of() : links;
    }
}
