package backend.academy.linktracker.bot;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class BotUpdateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void validUpdateShouldReturn200() throws Exception {

        mockMvc.perform(post("/updates").contentType(MediaType.APPLICATION_JSON).content("""
                        {
                          "chatId": 1,
                          "url": "https://github.com/test/repo"
                        }
                        """))
                .andExpect(status().isOk());
    }

    @Test
    void invalidUpdateShouldReturn400() throws Exception {

        mockMvc.perform(post("/updates").contentType(MediaType.APPLICATION_JSON).content("""
                        {
                          "url": "https://github.com/test/repo"
                        }
                        """))
                .andExpect(status().isBadRequest());
    }
}
