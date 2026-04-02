package backend.academy.linktracker.scrapper.newTests;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
public abstract class IntegrationTest {

    static final PostgreSQLContainer POSTGRES;

    static {
        POSTGRES = new PostgreSQLContainer("postgres:16")
                .withDatabaseName("scrapper")
                .withUsername("postgres")
                .withPassword("postgres");
        POSTGRES.start();
    }

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.liquibase.enabled", () -> "true");

        registry.add("app.database-access-type", () -> "jdbc");

        registry.add("app.github.token", () -> "test_token");
        registry.add("app.stackoverflow.key", () -> "test_key");
        registry.add("app.stackoverflow.access-token", () -> "test_access");

        registry.add("app.clients.github-url", () -> "http://localhost:8081");
        registry.add("app.clients.stackoverflow-url", () -> "http://localhost:8081");
        registry.add("app.clients.bot-url", () -> "http://localhost:8080");

        registry.add("app.scheduler.enable", () -> "false");
        registry.add("app.scheduler.interval", () -> "10s");
        registry.add("app.scheduler.force-check-delay", () -> "10s");
    }
}
