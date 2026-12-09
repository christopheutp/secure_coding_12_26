package fr.logistique.expedition;

import org.junit.jupiter.api.Test;

class CasLimitesTest {
    @Test
    void uriIncorrecte() throws Exception {
        Contrat.scenario("uri");
    }

    @Test
    void doublon() throws Exception {
        Contrat.scenario("doublon");
    }

    @Test
    void journal() throws Exception {
        Contrat.scenario("logs");
    }
}
