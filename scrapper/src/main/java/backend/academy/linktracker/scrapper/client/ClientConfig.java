package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.ApplicationConfig;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class ClientConfig {

    @Bean
    public RestClient githubRestClient(ApplicationConfig config, GithubProperties props) {
        return RestClient.builder()
                .baseUrl(config.clients().githubUrl())
                .defaultHeader("Authorization", "Bearer " + props.getToken())
                .build();
    }

    @Bean
    public RestClient stackoverflowRestClient(ApplicationConfig config) {
        return RestClient.builder().baseUrl(config.clients().stackoverflowUrl()).build();
    }

    @Bean
    public RestClient botRestClient(ApplicationConfig config) {
        return RestClient.builder().baseUrl(config.clients().botUrl()).build();
    }
}
