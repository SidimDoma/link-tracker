package backend.academy.linktracker.scrapper.newTests;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

import backend.academy.linktracker.scrapper.domain.Link;
import backend.academy.linktracker.scrapper.domain.repository.jdbc.JdbcChatRepository;
import backend.academy.linktracker.scrapper.domain.repository.jdbc.JdbcLinkRepository;
import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.Rollback;

class JdbcLinkRepositoryTest extends IntegrationTest {

    @Autowired
    private JdbcLinkRepository linkRepository;

    @Autowired
    private JdbcChatRepository chatRepository;

    @Test
    @Transactional
    @Rollback
    void shouldAddLinkAndSubscribeChat() {
        long chatId = 12345L;
        chatRepository.add(chatId);

        String url = "https://github.com/sanyok/repo";
        Long linkId = linkRepository.add(url);

        linkRepository.subscribe(chatId, linkId);

        List<Link> links = linkRepository.findAllByChatId(chatId);

        assertThat(links).hasSize(1);
        assertThat(links.get(0).url()).isEqualTo(url);
    }

    @Test
    @Transactional
    @Rollback
    void shouldFindOldLinks() {
        Long linkId = linkRepository.add("https://stackoverflow.com/q/1");

        OffsetDateTime oldTime = OffsetDateTime.now().minusDays(10).truncatedTo(ChronoUnit.SECONDS);
        linkRepository.updateLastCheckTime(linkId, oldTime);

        List<Link> oldLinks = linkRepository.findOldest(OffsetDateTime.now().minusMinutes(5), 10);

        assertThat(oldLinks).extracting(Link::id).contains(linkId);
    }
}
