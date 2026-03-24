package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.LinkUpdate;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class BotClient {

    private final RestClient botRestClient;

    public void sendUpdate(long chatId, String url) {
        botRestClient
                .post()
                .uri("/updates")
                .body(new LinkUpdate(chatId, url))
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw new RuntimeException(
                            "Бот вернул ошибку при получении обновления: " + response.getStatusCode());
                })
                .toBodilessEntity();
    }
}
