package fr.securecoding.access;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("relaxed")
class RelaxedAccessPolicyTest {
    @Autowired MockMvc mvc;

    @Test void authenticatedUserCanAccessOtherResources() throws Exception {
        mvc.perform(get("/documents/102").with(user("alice").roles("USER")))
                .andExpect(status().isOk()).andExpect(model().attribute("owner", "bob"));
        mvc.perform(get("/admin").with(user("alice").roles("USER")))
                .andExpect(status().isOk());
    }

    @Test void anonymousUserStillMustAuthenticate() throws Exception {
        mvc.perform(get("/documents/102")).andExpect(status().is3xxRedirection());
    }

    @Test void loginRetainsExistingSessionIdentifier() throws Exception {
        MockHttpSession session = new MockHttpSession();
        String before = session.getId();
        mvc.perform(post("/login").session(session).with(csrf())
                        .param("username", "alice").param("password", "Alice-Local-2026!"))
                .andExpect(redirectedUrl("/"));
        assertEquals(before, session.getId());
        mvc.perform(get("/documents/102").session(session)).andExpect(status().isOk());
    }
}
