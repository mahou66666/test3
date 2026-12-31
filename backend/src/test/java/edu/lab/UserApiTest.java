package edu.lab;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:lab;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa", "spring.datasource.password="
})
@org.springframework.security.test.context.support.WithMockUser(authorities="SCOPE_users:manage")
@AutoConfigureMockMvc
class UserApiTest {
    @Autowired MockMvc mvc;
    private static final String URL = "/api/users";
    private static final String BODY = """
        {"username":"alice","nickname":"Alice","email":"a@example.org"}
        """;

    @Test
    void crud() throws Exception {
        mvc.perform(post(URL).contentType("application/json").content(BODY))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.id").value(1));
        mvc.perform(post(URL).contentType("application/json").content(BODY))
            .andExpect(status().isConflict());
        mvc.perform(get(URL)).andExpect(jsonPath("$.data[0].username").value("alice"));
        mvc.perform(put(URL + "/1").contentType("application/json").content(BODY.replace("Alice","Bob")))
            .andExpect(status().isOk());
        mvc.perform(get(URL + "/1")).andExpect(jsonPath("$.data.nickname").value("Bob"));
        mvc.perform(delete(URL + "/1")).andExpect(status().isOk());
        mvc.perform(get(URL + "/1")).andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidEmail() throws Exception {
        mvc.perform(post(URL).contentType("application/json").content(BODY.replace("@","")))
            .andExpect(status().isBadRequest());
    }
}

