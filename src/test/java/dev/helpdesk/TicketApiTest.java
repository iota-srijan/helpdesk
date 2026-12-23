package dev.helpdesk;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TicketApiTest {

    @Autowired
    MockMvc mvc;

    /** Fails if anyone brings the N+1 back to the real inbox. */
    @Test
    void theRealInboxRunsOneQuery() throws Exception {
        mvc.perform(get("/api/tickets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(20))
                .andExpect(header().string("X-Query-Count", "1"));
    }

    @Test
    void openingAThreadRunsOneQuery() throws Exception {
        mvc.perform(get("/api/tickets/500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.replies.length()").value(4))
                .andExpect(header().string("X-Query-Count", "1"));
    }

    @Test
    @Transactional
    void aReplyIsAddedToTheThread() throws Exception {
        mvc.perform(post("/api/tickets/500/replies")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"message\":\"Refund sent.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.replies[4].message").value("Refund sent."));
    }

    @Test
    @Transactional
    void aClosedTicketRefusesReplies() throws Exception {
        mvc.perform(post("/api/tickets/500/close"))
                .andExpect(jsonPath("$.status").value("CLOSED"));
        mvc.perform(post("/api/tickets/500/replies")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"message\":\"Hello?\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void badInputIsRejected() throws Exception {
        mvc.perform(get("/api/tickets/99999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/tickets?size=5000")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/tickets/500/replies")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"message\":\" \"}"))
                .andExpect(status().isBadRequest());
    }
}
