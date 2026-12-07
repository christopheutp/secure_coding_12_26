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
class StrictAccessPolicyTest {
    @Autowired MockMvc mvc;

    @Test void anonymousUserMustAuthenticate() throws Exception {
        mvc.perform(get("/documents/101")).andExpect(status().is3xxRedirection());
    }

    @Test void ownershipAndRoleAreEnforced() throws Exception {
        mvc.perform(get("/documents/101").with(user("alice").roles("USER")))
                .andExpect(status().isOk()).andExpect(model().attribute("owner", "alice"));
        mvc.perform(get("/documents/102").with(user("alice").roles("USER")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin").with(user("alice").roles("USER")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
        mvc.perform(get("/documents/102").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test void loginRenewsExistingSessionAndLogoutInvalidatesIt() throws Exception {
        MockHttpSession session = new MockHttpSession();
        String before = session.getId();
        mvc.perform(post("/login").session(session).with(csrf())
                        .param("username", "alice").param("password", "Alice-Local-2026!"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/"));
        assertNotEquals(before, session.getId());
        mvc.perform(get("/documents/101").session(session)).andExpect(status().isOk());
        mvc.perform(post("/logout").session(session).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertTrue(session.isInvalid());
    }

    @Test void wrongPasswordIsRejected() throws Exception {
        mvc.perform(formLogin().user("alice").password("incorrect"))
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test void logoutWithoutCsrfIsRejected() throws Exception {
        mvc.perform(post("/logout").with(user("alice"))).andExpect(status().isForbidden());
    }
}

