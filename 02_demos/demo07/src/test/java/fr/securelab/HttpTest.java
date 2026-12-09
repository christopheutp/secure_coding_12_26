package fr.securelab;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Base64;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class HttpTest {
    @Autowired
    MockMvc mvc;

    private String auth(String user) {
        return "Basic " + Base64.getEncoder().encodeToString((user + ":" + user + "-local").getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    @Test
    void idor() throws Exception {
        mvc.perform(get("/api/idor/vulnerable/2").header("Authorization", auth("alice"))).andExpect(status().isOk()).andExpect(jsonPath("$.owner").value("bob"));
        mvc.perform(get("/api/idor/corrige/2").header("Authorization", auth("alice"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/idor/corrige/1").header("Authorization", auth("alice"))).andExpect(status().isOk());
        mvc.perform(get("/api/idor/corrige/99").header("Authorization", auth("alice"))).andExpect(status().isNotFound());
    }

    @Test
    void mass() throws Exception {
        String json = "{\"displayName\":\"New\",\"role\":\"ADMIN\"}";
        mvc.perform(post("/api/mass/vulnerable").contentType("application/json").content(json)).andExpect(status().isOk()).andExpect(jsonPath("$.role").value("ADMIN"));
        mvc.perform(post("/api/mass/corrige").contentType("application/json").content(json)).andExpect(status().isOk()).andExpect(jsonPath("$.role").value("USER")).andExpect(jsonPath("$.displayName").value("New"));
    }

    @Test
    void actuator() throws Exception {
        mvc.perform(get("/actuator/info")).andExpect(status().isOk()).andExpect(jsonPath("$.application.internal-zone").value("zone-privee-fictive"));
        mvc.perform(get("/actuator/secureinfo").header("Authorization", auth("alice"))).andExpect(status().isForbidden());
        mvc.perform(get("/actuator/secureinfo").header("Authorization", auth("admin"))).andExpect(status().isOk());
        mvc.perform(get("/actuator/secureinfo")).andExpect(status().isUnauthorized());
    }

    @Test
    void design() throws Exception {
        mvc.perform(get("/api/design/vulnerable/alice")).andExpect(status().isOk()).andExpect(jsonPath("$.state").value("APPROVED"));
        mvc.perform(get("/api/design/corrige/alice")).andExpect(status().isConflict()).andExpect(jsonPath("$.state").value("PENDING"));
        mvc.perform(get("/api/design/corrige/bob")).andExpect(status().isOk());
    }
}
