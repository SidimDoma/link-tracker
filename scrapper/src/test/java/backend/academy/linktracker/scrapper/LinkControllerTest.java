package backend.academy.linktracker.scrapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import backend.academy.linktracker.scrapper.service.LinkService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class LinkControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LinkService linkService;

    @AfterEach
    void tearDown() {
        linkService.clear();
    }

    @Test
    void addAndGetLink() throws Exception {

        mockMvc.perform(post("/tg-chat/1")).andExpect(status().isOk());

        mockMvc.perform(post("/links").contentType(MediaType.APPLICATION_JSON).content("""
                        {
                          "chatId":1,
                          "url":"https://github.com/test/repo",
                          "tags":[]
                        }
                        """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/links").param("chatId", "1")).andExpect(status().isOk());
    }

    @Test
    void deleteLink() throws Exception {

        mockMvc.perform(post("/tg-chat/1"));

        mockMvc.perform(post("/links").contentType(MediaType.APPLICATION_JSON).content("""
                        {
                          "chatId":1,
                          "url":"https://github.com/test/repo",
                          "tags":[]
                        }
                        """));

        mockMvc.perform(delete("/links").contentType(MediaType.APPLICATION_JSON).content("""
                        {
                          "chatId":1,
                          "url":"https://github.com/test/repo"
                        }
                        """))
                .andExpect(status().isOk());
    }

    @Test
    void addLinkToUnknownChat() throws Exception {

        mockMvc.perform(post("/links").contentType(MediaType.APPLICATION_JSON).content("""
                    {
                      "chatId":2,
                      "url":"https://github.com/test/repo",
                      "tags":[]
                    }
                    """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void duplicateLinkShouldFail() throws Exception {

        mockMvc.perform(post("/tg-chat/1"));

        mockMvc.perform(post("/links").contentType(MediaType.APPLICATION_JSON).content("""
                    {
                      "chatId":1,
                      "url":"https://github.com/test/repo",
                      "tags":[]
                    }
                    """))
                .andExpect(status().isOk());

        mockMvc.perform(post("/links").contentType(MediaType.APPLICATION_JSON).content("""
                    {
                      "chatId":1,
                      "url":"https://github.com/test/repo",
                      "tags":[]
                    }
                    """))
                .andExpect(status().isConflict());
    }
}
