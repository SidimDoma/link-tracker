package backend.academy.linktracker.scrapper.kafkaTests;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
public abstract class KafkaIntegrationTest {

    @Container
    protected static final KafkaContainer KAFKA = new KafkaContainer(DockerImageName.parse("apache/kafka:3.7.2"));

    protected static final WireMockServer WIREMOCK =
            new WireMockServer(options().dynamicPort());

    @BeforeAll
    static void startServers() {
        KAFKA.start();
        WIREMOCK.start();
        WireMock.configureFor("localhost", WIREMOCK.port());
    }

    @AfterAll
    static void stopServers() {
        WIREMOCK.stop();
    }

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
        registry.add("app.kafka.bootstrap-servers", KAFKA::getBootstrapServers);

        registry.add("app.clients.github-url", WIREMOCK::baseUrl);
        registry.add("app.clients.stackoverflow-url", WIREMOCK::baseUrl);
    }
}
