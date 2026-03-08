package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.properties.GithubProperties;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class ClientConfig {

    @Bean
    public RestClient githubRestClient(GithubProperties props) {
        return RestClient.builder()
                .baseUrl("https://api.github.com")
                .defaultHeader("Authorization", "Bearer " + props.getToken())
                .build();
    }

    @Bean
    public RestClient stackoverflowRestClient(StackoverflowProperties props) {
        return RestClient.builder().baseUrl("https://api.stackexchange.com/2.3").build();
    }

    @Bean
    public RestClient botRestClient() {
        return RestClient.builder().baseUrl("http://localhost:8081").build();
    }
}
