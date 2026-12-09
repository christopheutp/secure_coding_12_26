package fr.logistique.expedition;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import static fr.logistique.expedition.Modeles.*;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ApiTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper json;
    @Autowired
    Partenaires p;

    @Test
    void succes() throws Exception {
        envoyer(new Colis("EXP-9001", 1000, "nord", p.destination("nord").toString())).andExpect(status().isCreated()).andExpect(jsonPath("$.expeditions[0].reference").value("EXP-9001"));
    }

    @Test
    void refusDestination() throws Exception {
        envoyer(new Colis("EXP-9002", 1000, "nord", p.base() + "/interne")).andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("DESTINATION")).andExpect(jsonPath("$.identifiant").isString());
    }

    @Test
    void jsonInvalide() throws Exception {
        mvc.perform(post("/api/expeditions").contentType("application/json").content("{")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("ENTREE"));
    }

    private org.springframework.test.web.servlet.ResultActions envoyer(Colis c) throws Exception {
        return mvc.perform(post("/api/expeditions").contentType("application/json").content(json.writeValueAsString(new Demande(List.of(c), "contact", "fictif"))));
    }
}
