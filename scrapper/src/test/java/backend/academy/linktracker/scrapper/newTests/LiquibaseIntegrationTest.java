package backend.academy.linktracker.scrapper.newTests;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class LiquibaseIntegrationTest extends IntegrationTest {

    @Autowired
    private JdbcClient jdbcClient;

    @Test
    void shouldCreateTablesAfterMigrations() {
        Boolean chatsExist = jdbcClient
                .sql("SELECT EXISTS (SELECT FROM information_schema.tables WHERE table_name = 'chats')")
                .query(Boolean.class)
                .single();
        Boolean linksExist = jdbcClient
                .sql("SELECT EXISTS (SELECT FROM information_schema.tables WHERE table_name = 'links')")
                .query(Boolean.class)
                .single();

        assertThat(chatsExist).isTrue();
        assertThat(linksExist).isTrue();
    }
}
