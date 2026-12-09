package fr.billetterie;

public final class Modeles {
    private Modeles() {
    }

    public record Acteur(String nom, String role) {
        public boolean est(String attendu) {
            return role.equals(attendu);
        }
    }

    public record Evenement(String id, String titre, int prixCentimes, int places, boolean publie) {
    }

    public record Reservation(String reference, String client, String evenementId, int quantite, int totalCentimes,
                              String courriel, String statut, String demandeurRemboursement,
                              String validateurRemboursement) {
    }

    public record Achat(String reference, String evenementId, Integer quantite, Integer totalCentimes, String courriel,
                        String note) {
    }

    public record Decision(String motif) {
    }
}
