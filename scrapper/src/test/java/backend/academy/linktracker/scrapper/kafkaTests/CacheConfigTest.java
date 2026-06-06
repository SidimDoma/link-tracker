package backend.academy.linktracker.scrapper.kafkaTests;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.cache.RedisCacheManager;

@SpringBootTest
class CacheConfigTest {
    @Autowired
    private CacheManager cacheManager;

    @Test
    void shouldManagerBeRedisCacheManager() {
        assertThat(cacheManager).isInstanceOf(RedisCacheManager.class);
    }
}
