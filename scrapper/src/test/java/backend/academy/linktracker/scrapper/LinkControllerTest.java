package backend.academy.linktracker.scrapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import backend.academy.linktracker.scrapper.newTests.IntegrationTest;
import backend.academy.linktracker.scrapper.service.LinkService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class LinkControllerTest extends IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void addAndGetLink() throws Exception {
        long chatId = 100L;
        String uniqueUrl = "https://github.com/test/repo-" + java.util.UUID.randomUUID();

        mockMvc.perform(post("/tg-chat/" + chatId)).andExpect(status().isOk());

        mockMvc.perform(post("/links")
                .contentType(MediaType.APPLICATION_JSON)
                .content(String.format("{\"chatId\":%d,\"url\":\"%s\",\"tags\":[]}", chatId, uniqueUrl)))
            .andExpect(status().isOk());

        mockMvc.perform(get("/links").param("chatId", String.valueOf(chatId))).andExpect(status().isOk());
    }

    @Test
    void addLinkToUnknownChat() throws Exception {
        mockMvc.perform(post("/links").contentType(MediaType.APPLICATION_JSON).content("""
                {"chatId":999,"url":"https://github.com/test/repo","tags":[]}
                """)).andExpect(status().isNotFound());
    }

    @Test
    void duplicateLinkShouldFail() throws Exception {
        mockMvc.perform(post("/tg-chat/1"));

        mockMvc.perform(post("/links").contentType(MediaType.APPLICATION_JSON).content("""
                {"chatId":1,"url":"https://github.com/test/repo","tags":[]}
                """)).andExpect(status().isOk());

        mockMvc.perform(post("/links").contentType(MediaType.APPLICATION_JSON).content("""
                {"chatId":1,"url":"https://github.com/test/repo","tags":[]}
                """)).andExpect(status().isConflict());
    }
}
