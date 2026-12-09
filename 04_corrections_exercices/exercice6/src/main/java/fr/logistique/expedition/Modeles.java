package fr.logistique.expedition;

import java.util.List;

public final class Modeles {
    private Modeles() {
    }

    public record Colis(String reference, int poidsGrammes, String transporteur, String destination) {
    }

    public record Demande(List<Colis> colis, String contact, String token) {
    }

    public record Expedition(String reference, String transporteur, int poidsGrammes) {
    }

    public record Bilan(String identifiant, List<Expedition> expeditions) {
    }

    public record ReponseErreur(String identifiant, String code, String message) {
    }
}
