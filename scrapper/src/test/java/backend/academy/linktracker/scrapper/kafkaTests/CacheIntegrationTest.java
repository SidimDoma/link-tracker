package backend.academy.linktracker.scrapper.kafkaTests;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.config.JsonRedisSerializer;
import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.domain.repository.LinkRepository;
import backend.academy.linktracker.scrapper.service.LinkService;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.fasterxml.jackson.databind.jsontype.PolymorphicTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.redis.testcontainers.RedisContainer;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest
@Testcontainers
@Import(CacheIntegrationTest.RedisTestConfig.class)
public class CacheIntegrationTest {

    @Container
    private static final RedisContainer REDIS = new RedisContainer(DockerImageName.parse("valkey/valkey:8.0"));

    @Autowired
    private LinkService linkService;

    @Autowired
    private CacheManager cacheManager;

    @Autowired
    private RedisConnectionFactory redisConnectionFactory;

    @BeforeEach
    void clearCache() {
        cacheManager.getCacheNames().forEach(name -> cacheManager.getCache(name).clear());
        Mockito.reset(linkRepository);
    }

    @BeforeEach
    void setUp() {
        redisConnectionFactory.getConnection().serverCommands().flushDb();

        Mockito.reset(linkRepository);
    }

    @MockitoBean
    private LinkRepository linkRepository;

    @TestConfiguration
    @EnableCaching
    static class RedisTestConfig {
        @Bean
        @Primary
        public RedisConnectionFactory redisConnectionFactory() {
            RedisStandaloneConfiguration config =
                    new RedisStandaloneConfiguration(REDIS.getHost(), REDIS.getMappedPort(6379));
            return new LettuceConnectionFactory(config);
        }

        @Bean
        public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

            PolymorphicTypeValidator ptv = BasicPolymorphicTypeValidator.builder()
                    .allowIfBaseType(Object.class)
                    .build();

            mapper.activateDefaultTyping(ptv, ObjectMapper.DefaultTyping.EVERYTHING, JsonTypeInfo.As.PROPERTY);

            JsonRedisSerializer<Object> serializer = new JsonRedisSerializer<>(mapper, Object.class);

            RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                    .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(serializer));

            return RedisCacheManager.builder(connectionFactory)
                    .cacheDefaults(config)
                    .build();
        }
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", REDIS::getHost);
        registry.add("spring.data.redis.port", () -> REDIS.getMappedPort(6379));
        registry.add("spring.data.redis.cluster.nodes", () -> "");
        registry.add("app.scheduler.enable", () -> "false");
    }

    @Test
    void getLinks_shouldCacheResult() {
        long chatId = 123L;
        List<Link> mockLinks = List.of(new Link(
                123L,
                "https://github.com",
                OffsetDateTime.now(),
                OffsetDateTime.now(),
                OffsetDateTime.now(),
                List.of("java", "spring")));

        when(linkRepository.findAllByChatId(chatId)).thenReturn(mockLinks);

        linkService.getLinks(chatId);

        linkService.getLinks(chatId);

        verify(linkRepository, times(1)).findAllByChatId(chatId);
    }

    @Test
    void addLink_shouldEvictCache() {
        long chatId = 123L;

        linkService.getLinks(chatId);

        linkService.addLink(chatId, "https://google.com", List.of());

        linkService.getLinks(chatId);

        verify(linkRepository, times(2)).findAllByChatId(chatId);
    }
}
