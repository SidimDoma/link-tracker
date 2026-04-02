package backend.academy.linktracker.scrapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class TgChatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void registerChat() throws Exception {

        mockMvc.perform(post("/tg-chat/1")).andExpect(status().isOk());
    }

    @Test
    void deleteUnknownChat() throws Exception {

        mockMvc.perform(delete("/tg-chat/999")).andExpect(status().isNotFound());
    }
}
