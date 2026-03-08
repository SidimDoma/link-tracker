package backend.academy.linktracker.scrapper;

import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.scrapper.updateChecker.GithubUpdateChecker;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;

@ExtendWith(MockitoExtension.class)
class GithubUpdateCheckerTest {

    @Mock
    private RestClient githubClient;

    @InjectMocks
    private GithubUpdateChecker checker;

    @Test
    void supportsGithubLinks() {

        assertTrue(checker.supports("https://github.com/user/repo"));
    }
}
