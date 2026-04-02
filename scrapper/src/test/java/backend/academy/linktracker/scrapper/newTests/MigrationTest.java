package backend.academy.linktracker.scrapper.newTests;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

class MigrationTest extends IntegrationTest {

    @Autowired
    private JdbcClient jdbcClient;

    @Test
    void tableShouldHaveCorrectColumns() {
        var columns = jdbcClient.sql("""
            SELECT column_name
            FROM information_schema.columns
            WHERE table_name = 'links'
            """).query(String.class).list();

        assertThat(columns).contains("id", "url", "last_check_time", "last_update_time", "created_at");
    }
}
