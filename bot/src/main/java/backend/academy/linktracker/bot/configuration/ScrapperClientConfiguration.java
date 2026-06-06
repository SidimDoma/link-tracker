package backend.academy.linktracker.bot.configuration;

import backend.academy.linktracker.bot.ApplicationConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class ScrapperClientConfiguration {

    @Bean
    public RestClient scrapperRestClient(ApplicationConfig config) {
        return RestClient.builder().baseUrl(config.scrapperUrl()).build();
    }
}
