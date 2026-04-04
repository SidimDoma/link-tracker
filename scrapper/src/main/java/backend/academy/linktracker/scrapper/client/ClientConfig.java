package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.ApplicationConfig;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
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

    @Bean
    public ExecutorService scrapperExecutor(ApplicationConfig config) {
        return Executors.newFixedThreadPool(config.scheduler().threads());
    }

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return mapper;
    }
}
