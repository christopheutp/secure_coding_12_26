package fr.securelab;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class LaboratoireHttpTest {
    @Autowired
    MockMvc mvc;

    @Test
    void accueil() throws Exception {
        mvc.perform(get("/index.html")).andExpect(status().isOk());
    }

    @Test
    void casNormaux() throws Exception {
        for (String version : new String[]{"vulnerable", "corrige"}) {
            verifier("xxe", version, "normal", 200, "Bonjour");
            verifier("xpath", version, "normal", 200, "[alpha]");
            verifier("ssrf", version, "normal", 200, "CONTENU_PUBLIC");
            verifier("exceptions", version, "normal", 200, "Fichier réellement créé : true");
            verifier("logs", version, "normal", 200, "AUTH_SUCCESS");
        }
    }

    @Test
    void casAnormaux() throws Exception {
        verifier("xxe", "vulnerable", "anormal", 200, "CONFIDENTIEL_FICTIF_42");
        verifier("xxe", "corrige", "anormal", 400, "Document XML refusé");
        verifier("xpath", "vulnerable", "anormal", 200, "[alpha, beta]");
        verifier("xpath", "corrige", "anormal", 200, "[]");
        verifier("ssrf", "vulnerable", "anormal", 200, "INFORMATION_INTERNE_FICTIVE");
        verifier("ssrf", "corrige", "anormal", 403, "Destination refusée");
        verifier("exceptions", "vulnerable", "anormal", 200, "Fichier réellement créé : false");
        verifier("exceptions", "corrige", "anormal", 500, "Fichier réellement créé : false");
        verifier("logs", "vulnerable", "anormal", 200, "TOKEN_FICTIF_42");
        mvc.perform(post("/api/logs/corrige/anormal")).andExpect(status().isOk()).andExpect(jsonPath("$.sortie", containsString("AUTH_DENIED"))).andExpect(jsonPath("$.sortie", not(containsString("TOKEN_FICTIF_42")))).andExpect(jsonPath("$.sortie", not(containsString("\nINFO AUTH_SUCCESS user=admin"))));
    }

    @Test
    void scenariosFermes() throws Exception {
        mvc.perform(post("/api/ssrf/vulnerable/autre")).andExpect(status().isBadRequest());
    }

    private void verifier(String faille, String version, String cas, int code, String texte) throws Exception {
        mvc.perform(post("/api/{faille}/{version}/{cas}", faille, version, cas)).andExpect(status().is(code)).andExpect(jsonPath("$.sortie", containsString(texte)));
    }
}
