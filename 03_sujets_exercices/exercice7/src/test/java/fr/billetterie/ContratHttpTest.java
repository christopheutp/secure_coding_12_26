package fr.billetterie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
@AutoConfigureMockMvc
class ContratHttpTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @BeforeEach void initialiser() {
        jdbc.update("DELETE FROM reservation WHERE reference NOT IN ('RES-ALICE','RES-BOB')");
        jdbc.update("UPDATE reservation SET statut='CONFIRMEE', demandeur_remboursement=NULL, validateur_remboursement=NULL");
        jdbc.update("UPDATE evenement SET places=CASE id WHEN 'EV-100' THEN 20 WHEN 'EV-200' THEN 12 WHEN 'EV-300' THEN 8 ELSE 0 END");
    }
    private int places() { return jdbc.queryForObject("SELECT places FROM evenement WHERE id='EV-100'",Integer.class); }
    private String achat(String ref, String evenement, String extra) {
        return "{\"reference\":\""+ref+"\",\"evenementId\":\""+evenement+"\",\"quantite\":1,\"courriel\":\"client@example.invalid\""+extra+"}";
    }
    private void decision(String ref,String action,String agent,int status) throws Exception {
        mvc.perform(post("/api/remboursements/"+ref+"/"+action).with(user(agent).roles("AGENT")).with(csrf())
                .contentType("application/json").content("{\"motif\":\"Annulation\"}"))
                .andExpect(status().is(status));
    }
    @Test void cataloguePublic() throws Exception {
        mvc.perform(get("/api/evenements").with(user("alice").roles("CLIENT")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(3));
    }
    @Test void rechercheTitreLitteral() throws Exception {
        mvc.perform(get("/api/evenements").param("q","L'atelier").with(user("alice").roles("CLIENT")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].id").value("EV-200"));
    }
    @Test void recherchePourcentageLitteral() throws Exception {
        mvc.perform(get("/api/evenements").param("q","%").with(user("alice").roles("CLIENT")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }
    @Test void consultationPersonnelle() throws Exception {
        mvc.perform(get("/api/reservations/RES-ALICE").with(user("alice").roles("CLIENT")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.client").value("alice"));
    }
    @Test void consultationAutreCompte() throws Exception {
        mvc.perform(get("/api/reservations/RES-BOB").with(user("alice").roles("CLIENT"))).andExpect(status().isForbidden());
    }
    @Test void achatNormal() throws Exception {
        mvc.perform(post("/api/achats").with(user("alice").roles("CLIENT")).with(csrf()).contentType("application/json")
                .content(achat("RES-NEW","EV-100",""))).andExpect(status().isCreated()).andExpect(jsonPath("$.totalCentimes").value(2500));
        assertEquals(19,places());
    }
    @Test void tarifCatalogue() throws Exception {
        mvc.perform(post("/api/achats").with(user("alice").roles("CLIENT")).with(csrf()).contentType("application/json")
                .content(achat("RES-NEW","EV-100",",\"totalCentimes\":1"))).andExpect(status().isCreated()).andExpect(jsonPath("$.totalCentimes").value(2500));
    }
    @Test void evenementNonPublie() throws Exception {
        mvc.perform(post("/api/achats").with(user("alice").roles("CLIENT")).with(csrf()).contentType("application/json")
                .content(achat("RES-NEW","EV-300",""))).andExpect(status().isNotFound());
    }
    @Test void referenceExistante() throws Exception {
        mvc.perform(post("/api/achats").with(user("alice").roles("CLIENT")).with(csrf()).contentType("application/json")
                .content(achat("RES-ALICE","EV-100",""))).andExpect(status().isConflict());
        assertEquals(20,places());
    }
    @Test void evenementComplet() throws Exception {
        mvc.perform(post("/api/achats").with(user("alice").roles("CLIENT")).with(csrf()).contentType("application/json")
                .content(achat("RES-NEW","EV-400",""))).andExpect(status().isConflict());
    }
    @Test void deuxAgents() throws Exception {
        decision("RES-ALICE","demande","clara",200);
        decision("RES-ALICE","validation","clara",403);
        assertEquals(20,places());
        decision("RES-ALICE","validation","david",200);
        assertEquals(22,places());
        decision("RES-ALICE","validation","david",409);
        assertEquals(22,places());
    }
    @Test void supervision() throws Exception {
        mvc.perform(get("/actuator/info").with(user("alice").roles("CLIENT"))).andExpect(status().isForbidden());
        mvc.perform(get("/actuator/info").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
    }
    @Test void requeteSansCsrf() throws Exception {
        mvc.perform(post("/api/achats").with(user("alice").roles("CLIENT")).contentType("application/json")
                .content(achat("RES-NEW","EV-100",""))).andExpect(status().isForbidden());
    }
}
