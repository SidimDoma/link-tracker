package backend.academy.linktracker.scrapper.newTests;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
@Import(IntegrationTest.RedisTestConfig.class)
public abstract class IntegrationTest {

    static final PostgreSQLContainer POSTGRES;
    static final GenericContainer<?> REDIS;
    static final KafkaContainer KAFKA;

    static {
        POSTGRES = new PostgreSQLContainer("postgres:16")
                .withDatabaseName("scrapper")
                .withUsername("postgres")
                .withPassword("postgres");
        POSTGRES.start();
    }

    static {
        REDIS = new GenericContainer<>(DockerImageName.parse("redis:7.2-alpine")).withExposedPorts(6379);
        REDIS.start();
    }

    static {
        KAFKA = new KafkaContainer(DockerImageName.parse("apache/kafka:3.7.2"));
        KAFKA.start();
    }

    @TestConfiguration
    static class RedisTestConfig {
        @Bean
        @Primary
        public RedisConnectionFactory redisConnectionFactory() {
            RedisStandaloneConfiguration config =
                    new RedisStandaloneConfiguration(REDIS.getHost(), REDIS.getFirstMappedPort());
            return new LettuceConnectionFactory(config);
        }
    }

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.liquibase.enabled", () -> "true");

        registry.add("spring.cache.type", () -> "redis");

        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
        registry.add("spring.kafka.admin.properties.replication.factor", () -> "1");

        registry.add("app.scheduler.enable", () -> "false");
    }
}
