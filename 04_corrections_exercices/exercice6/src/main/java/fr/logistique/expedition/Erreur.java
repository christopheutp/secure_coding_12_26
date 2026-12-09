package fr.logistique.expedition;

public final class Erreur extends RuntimeException {
    public enum Code {
        ENTREE(400, "Demande invalide"), DESTINATION(403, "Destination interdite"), CONFLIT(409, "Référence déjà enregistrée"), REFUS(422, "Transporteur indisponible pour ce colis"), PARTENAIRE(502, "Réponse du partenaire inutilisable"), DELAI(504, "Délai du partenaire dépassé"), INTERNE(500, "Erreur interne");
        public final int statut;
        public final String message;

        Code(int statut, String message) {
            this.statut = statut;
            this.message = message;
        }
    }

    public final Code code;
    public final String identifiant;

    public Erreur(Code code) {
        this(code, null);
    }

    public Erreur(Code code, String identifiant) {
        super(code.message);
        this.code = code;
        this.identifiant = identifiant;
    }
}
