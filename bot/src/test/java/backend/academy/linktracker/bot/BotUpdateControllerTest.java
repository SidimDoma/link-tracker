package backend.academy.linktracker.bot;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(
        properties = {
            "app.use-queue=false",
            "spring.kafka.bootstrap-servers=localhost:1",
            "spring.main.allow-bean-definition-overriding=true"
        })
@AutoConfigureMockMvc
class BotUpdateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void validUpdateShouldReturn200() throws Exception {
        mockMvc.perform(post("/updates").contentType(MediaType.APPLICATION_JSON).content("""
                        {
                          "id": 1,
                          "url": "https://github.com/test/repo",
                          "detail": {
                            "author": "test",
                            "title": "test",
                            "contentPreview": "test",
                            "createdAt": "2023-10-10T10:10:10Z",
                            "eventType": "UPDATE"
                          },
                          "chatId": 123
                        }
                        """))
                .andExpect(status().isOk());
    }

    @Test
    void invalidUpdateShouldReturn400() throws Exception {
        mockMvc.perform(post("/updates").contentType(MediaType.APPLICATION_JSON).content("""
                    {
                      "chatId": "not-a-long",
                      "url": []
                    }
                    """))
                .andExpect(status().isBadRequest());
    }
}
