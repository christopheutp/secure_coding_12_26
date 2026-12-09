package fr.logistique.expedition;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ContratTest {
    @ParameterizedTest
    @ValueSource(strings = {"normal", "poids", "interne", "incoherent", "refus", "indispo", "redirect", "timeout", "logs"})
    void contrat(String nom) throws Exception {
        Contrat.scenario(nom);
    }
}
